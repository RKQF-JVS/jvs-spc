package cn.bctools.spc.controller;

import cn.bctools.common.utils.R;
import cn.bctools.permission.dto.AuthRole;
import cn.bctools.permission.enums.OperationType;
import cn.bctools.permission.utils.AuthVerifyUtils;
import cn.bctools.spc.dto.InspectionItemDto;
import cn.bctools.spc.entity.InspectionItem;
import cn.bctools.spc.entity.MessageNotifyConfig;
import cn.bctools.spc.service.InspectionItemService;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 检测项目管理
 */
@RestController
@RequestMapping("/inspection/item")
@AllArgsConstructor
@Tag(name = "检测项目管理")
public class InspectionItemController {

    private final InspectionItemService inspectionItemService;

    private static final List<OperationType> ITEM_PERMISSIONS = List.of(
            OperationType.查看, OperationType.编辑, OperationType.删除
    );

    @GetMapping("/list/{processId}")
    @Operation(summary = "根据工序ID查询检测项目列表")
    public R<List<InspectionItem>> list(@PathVariable String processId) {
        List<InspectionItem> list = inspectionItemService.listByProcessId(processId);
        list.forEach(this::setPermission);
        // 过滤掉无任何权限的项
        list.removeIf(item -> item.getOperationList() == null || item.getOperationList().isEmpty());
        return R.ok(list);
    }

    @PostMapping
    @Operation(summary = "新增检测项目")
    public R<InspectionItem> add(@RequestBody InspectionItemDto dto) {
        InspectionItem item = new InspectionItem();
        item.setProcessId(dto.getProcessId())
                .setName(dto.getName())
                .setUnit(dto.getUnit())
                .setDataType(dto.getDataType())
                .setSamplingMethod(dto.getSamplingMethod())
                .setSamplingConfig(dto.getSamplingConfig())
                .setOverflowStrategy(dto.getOverflowStrategy())
                .setUsl(dto.getUsl())
                .setLsl(dto.getLsl())
                .setTargetValue(dto.getTargetValue())
                .setCpkTarget(dto.getCpkTarget())
                .setAbnormalRules(dto.getAbnormalRules())
                .setOwner(dto.getOwner())
                .setRoleType(false);
        inspectionItemService.validate(item);
        inspectionItemService.save(item);
        return R.ok(item);
    }

    @PutMapping
    @Operation(summary = "修改检测项目（不含权限字段）")
    public R<Boolean> update(@RequestBody InspectionItemDto dto) {
        InspectionItem existing = inspectionItemService.getById(dto.getId());
        checkPermission(existing, OperationType.编辑);
        InspectionItem item = new InspectionItem();
        item.setId(dto.getId())
                .setProcessId(dto.getProcessId())
                .setName(dto.getName())
                .setUnit(dto.getUnit())
                .setDataType(dto.getDataType())
                .setSamplingMethod(dto.getSamplingMethod())
                .setSamplingConfig(dto.getSamplingConfig())
                .setOverflowStrategy(dto.getOverflowStrategy())
                .setUsl(dto.getUsl())
                .setLsl(dto.getLsl())
                .setTargetValue(dto.getTargetValue())
                .setCpkTarget(dto.getCpkTarget())
                .setAbnormalRules(dto.getAbnormalRules())
                .setOwner(dto.getOwner());
        inspectionItemService.validate(item);
        return R.ok(inspectionItemService.updateById(item));
    }

    @PutMapping("/permission")
    @Operation(summary = "单独保存权限配置（仅修改权限字段）")
    public R<Boolean> savePermission(@RequestBody PermissionSetDto dto) {
        InspectionItem existing = inspectionItemService.getById(dto.getItemId());
        if (existing == null) {
            throw new RuntimeException("检测项不存在");
        }
        checkPermission(existing, OperationType.编辑);
        LambdaUpdateWrapper<InspectionItem> wrapper = new LambdaUpdateWrapper<InspectionItem>()
                .eq(InspectionItem::getId, dto.getItemId())
                .set(InspectionItem::getRoleType, dto.getRoleType() != null ? dto.getRoleType() : false)
                .set(InspectionItem::getRole, JSONUtil.toJsonStr(dto.getRole()));
        return R.ok(inspectionItemService.update(wrapper));
    }

    @PutMapping("/message-config")
    @Operation(summary = "单独保存消息通知配置（仅修改消息配置字段）")
    public R<Boolean> saveMessageConfig(@RequestBody MessageConfigSetDto dto) {
        InspectionItem existing = inspectionItemService.getById(dto.getItemId());
        if (existing == null) {
            throw new RuntimeException("检测项不存在");
        }
        checkPermission(existing, OperationType.编辑);
        LambdaUpdateWrapper<InspectionItem> wrapper = new LambdaUpdateWrapper<InspectionItem>()
                .eq(InspectionItem::getId, dto.getItemId())
                .set(InspectionItem::getMessageNotifyConfigs,JSONUtil.toJsonStr(dto.getConfigs()));
        return R.ok(inspectionItemService.update(wrapper));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除检测项目")
    public R<Boolean> delete(@PathVariable String id) {
        InspectionItem existing = inspectionItemService.getById(id);
        checkPermission(existing, OperationType.删除);
        return R.ok(inspectionItemService.removeById(id));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取检测项目详情")
    public R<InspectionItem> detail(@PathVariable String id) {
        InspectionItem item = inspectionItemService.getById(id);
        checkPermission(item, OperationType.查看);
        setPermission(item);
        return R.ok(item);
    }

    /**
     * 权限校验
     */
    private void checkPermission(InspectionItem item, OperationType operation) {
        if (item == null) {
            return;
        }
        Boolean verified = AuthVerifyUtils.verify(item.getRoleType(), item.getRole(),
                item.getCreateById(), ITEM_PERMISSIONS, operation);
        if (!Boolean.TRUE.equals(verified)) {
            throw new RuntimeException("无" + operation.name() + "权限");
        }
    }

    /**
     * 回填操作权限列表
     */
    private void setPermission(InspectionItem item) {
        if (item == null) {
            return;
        }
        List<OperationType> operations = AuthVerifyUtils.getOperationList(
                item.getRoleType(), item.getRole(), item.getCreateById(), ITEM_PERMISSIONS);
        item.setOperationList(operations);
    }

    /**
     * 权限设置请求体
     */
    @lombok.Data
    public static class PermissionSetDto {
        @io.swagger.v3.oas.annotations.media.Schema(description = "检测项ID")
        private String itemId;
        @io.swagger.v3.oas.annotations.media.Schema(description = "权限类型：false=公开，true=自定义")
        private Boolean roleType;
        @io.swagger.v3.oas.annotations.media.Schema(description = "权限组配置")
        private List<AuthRole> role;
    }

    /**
     * 消息通知配置请求体
     */
    @lombok.Data
    public static class MessageConfigSetDto {
        @io.swagger.v3.oas.annotations.media.Schema(description = "检测项ID")
        private String itemId;
        @io.swagger.v3.oas.annotations.media.Schema(description = "消息通知配置列表")
        private List<MessageNotifyConfig> configs;
    }
}
