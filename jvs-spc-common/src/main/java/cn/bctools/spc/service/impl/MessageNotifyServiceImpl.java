package cn.bctools.spc.service.impl;

import cn.bctools.common.entity.dto.UserDto;
import cn.bctools.common.utils.function.Get;
import cn.bctools.common.utils.R;
import cn.bctools.common.utils.SpringContextUtil;
import cn.bctools.common.utils.TenantContextHolder;
import cn.bctools.message.api.MessageServiceAPI;
import cn.bctools.message.dto.MessageDTO;
import cn.bctools.message.dto.payload.AliSms;
import cn.bctools.message.dto.payload.BasicPayload;
import cn.bctools.message.dto.payload.Email;
import cn.bctools.message.dto.payload.InsideNotice;
import cn.bctools.message.dto.payload.wechatofficialaccount.WechatOfficialAccount;
import cn.bctools.message.dto.payload.wechatofficialaccount.WechatTemplate;
import cn.bctools.message.enums.MessageTypeEnum;
import cn.bctools.spc.entity.InspectionItem;
import cn.bctools.spc.entity.MessageNotifyConfig;
import cn.bctools.spc.entity.MessageTemplate;
import cn.bctools.spc.service.InspectionItemService;
import cn.bctools.spc.service.MessageNotifyService;
import cn.bctools.spc.service.MessageTemplateService;
import cn.bctools.system.api.AuthUserServiceApi;
import cn.bctools.system.dto.SearchUserDto;
import cn.bctools.system.dto.UserExtensionDto;
import cn.bctools.system.enums.UserQueryType;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 消息通知触发服务
 * <p>在异常检测、控制限固化等事件发生时，根据检测项的消息通知配置，通过 MessageServiceAPI 发送通知</p>
 */
@Slf4j
@Service
@AllArgsConstructor
public class MessageNotifyServiceImpl implements MessageNotifyService {

    private final InspectionItemService inspectionItemService;
    private final MessageTemplateService messageTemplateService;
    private final MessageServiceAPI messageServiceAPI;
    private final AuthUserServiceApi authUserServiceApi;

    private static final MessageDTO.Sender SENDER = new MessageDTO.Sender().setUserId("0").setUserName("SPC统计过程控制");

    @Override
    public void notifyAbnormal(String inspectionItemId, Map<String, Object> params) {
        List<MessageNotifyConfig> configs = getConfigs(inspectionItemId);
        for (MessageNotifyConfig cfg : configs) {
            if (!Boolean.TRUE.equals(cfg.getEnabled())) {
                continue;
            }
            if (!"ABNORMAL".equals(cfg.getTriggerCondition())) {
                continue;
            }
            sendNotification(cfg, params);
        }
    }

    @Override
    public void notifyFixed(String inspectionItemId, Map<String, Object> params) {
        List<MessageNotifyConfig> configs = getConfigs(inspectionItemId);
        for (MessageNotifyConfig cfg : configs) {
            if (!Boolean.TRUE.equals(cfg.getEnabled())) {
                continue;
            }
            if (!"FIXED".equals(cfg.getTriggerCondition())) {
                continue;
            }
            sendNotification(cfg, params);
        }
    }

    @Override
    public List<MessageNotifyConfig> getConfigs(String inspectionItemId) {
        InspectionItem item = inspectionItemService.getById(inspectionItemId);
        if (item == null || item.getMessageNotifyConfigs() == null) {
            return Collections.emptyList();
        }
        return item.getMessageNotifyConfigs();
    }

    /**
     * 发送单条通知
     * 解析接收人 → 构建Payload → 组装MessageDTO → 调用MessageServiceAPI发送
     */
    private void sendNotification(MessageNotifyConfig cfg, Map<String, Object> params) {
        if (cfg.getTemplateId() == null) {
            return;
        }
        MessageTemplate template = messageTemplateService.getById(cfg.getTemplateId());
        if (template == null) {
            log.warn("消息模板[{}]不存在，跳过通知", cfg.getTemplateId());
            return;
        }
        if (CollectionUtil.isEmpty(cfg.getReceivers())) {
            log.warn("通知配置无接收人，跳过发送");
            return;
        }

        // 1. 解析接收人 → 展开为实际用户列表
        List<UserDto> userDtos = resolveUsers(cfg.getReceivers());
        if (CollectionUtil.isEmpty(userDtos)) {
            log.warn("接收人解析结果为空，跳过发送");
            return;
        }

        // 2. 根据消息类型构建Payload
        MessageTypeEnum messageType = MessageTypeEnum.valueOf(template.getMessageType());
        BasicPayload payload = buildPayload(messageType, template, params);
        if (payload == null) {
            log.warn("不支持的消息类型: {}", template.getMessageType());
            return;
        }

        // 3. 构建接收人列表（带receiverConfig）
        List<MessageDTO.Receiver> receivers = userDtos.stream()
                .map(e -> new MessageDTO.Receiver()
                        .setUserId(e.getId())
                        .setUserName(e.getRealName())
                        .setReceiverConfig(getReceiverConfig(messageType, e)))
                .collect(Collectors.toList());

        // 4. 组装MessageDTO并发送
        MessageDTO<BasicPayload> messageDTO = new MessageDTO<>();
        messageDTO
                .setTenantId(TenantContextHolder.getTenantId())
                .setReceivers(receivers)
                .setSender(SENDER)
                .setClientCode(SpringContextUtil.getApplicationContextName())
                .setPayload(payload);
        try {
            R<String> result = messageServiceAPI.send(messageDTO);
            if (result.is()) {
                log.info("消息发送成功, 类型={}, 标题={}, 接收人={}, 批次号={}",
                        messageType, template.getTitle(),
                        receivers.stream().map(MessageDTO.Receiver::getUserName).collect(Collectors.joining(",")),
                        result.getData());
            } else {
                log.error("消息发送失败: {}", result.getMsg());
            }
        } catch (Exception e) {
            log.error("消息发送异常: {}", e.getMessage(), e);
        }
    }

    /**
     * 将检测项中的接收人配置（user/role/dept）展开为实际用户列表
     */
    private List<UserDto> resolveUsers(List<MessageNotifyConfig.Receiver> receivers) {
        List<String> userIds = new ArrayList<>();
        List<String> roleIds = new ArrayList<>();
        List<String> deptIds = new ArrayList<>();
        for (MessageNotifyConfig.Receiver r : receivers) {
            switch (r.getType() == null ? "user" : r.getType()) {
                case "role" -> roleIds.add(r.getId());
                case "dept" -> deptIds.add(r.getId());
                default -> userIds.add(r.getId());
            }
        }
        SearchUserDto searchUserDto = new SearchUserDto();
        searchUserDto.setType(UserQueryType.or);
        if (!userIds.isEmpty()) {
            searchUserDto.setUserIds(userIds);
        }
        if (!roleIds.isEmpty()) {
            searchUserDto.setRoleIds(roleIds);
        }
        if (!deptIds.isEmpty()) {
            searchUserDto.setDeptIds(deptIds);
        }
        try {
            R<List<UserDto>> r = authUserServiceApi.userSearch(searchUserDto);
            if (r.is() && r.getData() != null) {
                return new ArrayList<>(r.getData().stream()
                        .collect(Collectors.toMap(UserDto::getId, Function.identity(), (v1, v2) -> v1))
                        .values());
            }
            log.error("用户查询失败: {}", r.getMsg());
        } catch (Exception e) {
            log.error("用户查询异常: {}", e.getMessage(), e);
        }
        return Collections.emptyList();
    }

    /**
     * 根据消息类型构建对应Payload
     */
    private BasicPayload buildPayload(MessageTypeEnum messageType, MessageTemplate template, Map<String, Object> params) {
        return switch (messageType) {
            case INSIDE_NOTIFICATION -> {
                InsideNotice notice = new InsideNotice();
                notice.setTitle(renderTemplate(template.getTitle(), params));
                notice.setContent(renderTemplate(template.getContent(), params));
                yield notice;
            }
            case EMAIL -> {
                Email email = new Email();
                email.setTitle(renderTemplate(template.getTitle(), params));
                email.setContent(renderTemplate(template.getContent(), params));
                yield email;
            }
            case ALI_SMS -> {
                AliSms sms = new AliSms();
                sms.setTemplateCode(template.getAliSmsTemplateCode());
                // 根据 bindingList 映射关系构建短信参数：placeholder(第三方占位符) → ref(业务参数key)
                Map<String, Object> smsParams = new HashMap<>();
                if (template.getBindingList() != null) {
                    for (MessageTemplate.BindingItem b : template.getBindingList()) {
                        String paramKey = b.getRef() != null ? b.getRef() : b.getPlaceholder();
                        Object val = params.get(paramKey);
                        if (val != null) {
                            // 提取 ${xxx} 中的 key 作为短信参数名
                            String name = b.getPlaceholder().replaceAll("\\$\\{|}", "");
                            smsParams.put(name, val);
                        }
                    }
                }
                sms.setTemplateParam(JSONUtil.toJsonStr(smsParams));
                yield sms;
            }
            case WECHAT_OFFICIAL_ACCOUNT_TEMPLATE -> {
                WechatOfficialAccount.Template wxTemplate = new WechatOfficialAccount.Template();
                wxTemplate.setWechatTemplateId(template.getWxMpTemplateId());
                if (template.getBindingList() != null) {
                    List<WechatTemplate> list = template.getBindingList().stream()
                            .map(b -> {
                                String paramKey = b.getRef() != null ? b.getRef() : b.getPlaceholder();
                                // 提取 {{xxx.DATA}} 中的 key 作为微信模板变量名
                                String name = b.getPlaceholder().replaceAll("\\{\\{|\\.DATA}}", "");
                                return new WechatTemplate()
                                        .setName(name)
                                        .setValue(StrUtil.toStringOrNull(params.get(paramKey)))
                                        .setColor("#434343");
                            })
                            .collect(Collectors.toList());
                    wxTemplate.setTemplateDataList(list);
                }
                yield wxTemplate;
            }
            default -> null;
        };
    }

    /**
     * 根据消息类型获取接收人配置（邮箱/手机号/openId/用户ID）
     */
    private String getReceiverConfig(MessageTypeEnum messageType, UserDto userDto) {
        return switch (messageType) {
            case EMAIL -> userDto.getEmail();
            case ALI_SMS -> userDto.getPhone();
            case INSIDE_NOTIFICATION -> userDto.getId();
            case WECHAT_OFFICIAL_ACCOUNT_TEMPLATE ->
                    Optional.ofNullable(userDto)
                            .map(UserDto::getExceptions)
                            .map(e -> e.get(Get.name(UserExtensionDto::getOpenId)))
                            .map(StrUtil::toStringOrNull)
                            .orElse(null);
            default -> null;
        };
    }

    /**
     * 渲染模板内容，替换 ${key} 占位符
     */
    private String renderTemplate(String template, Map<String, Object> params) {
        if (template == null || params == null || params.isEmpty()) {
            return template;
        }
        Pattern pattern = Pattern.compile("\\$\\{([^}]+)}");
        Matcher matcher = pattern.matcher(template);
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            String key = matcher.group(1);
            Object val = params.get(key);
            matcher.appendReplacement(sb, val != null ? val.toString() : matcher.group(0));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }
}
