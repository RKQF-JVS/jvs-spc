package cn.bctools.spc.entity;

import cn.bctools.database.entity.po.BasalPo;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 消息模板实体
 */
@Data
@Accessors(chain = true)
@TableName(value = "spc_message_template", autoResultMap = true)
public class MessageTemplate extends BasalPo implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    @Schema(description = "主键")
    private String id;

    @Schema(description = "模板名称")
    private String name;

    @Schema(description = "消息类型：INSIDE_NOTIFICATION-站内信, EMAIL-邮件, ALI_SMS-短信, WECHAT_OFFICIAL_ACCOUNT_TEMPLATE-公众号模板")
    private String messageType;

    @Schema(description = "消息标题")
    private String title;

    @Schema(description = "消息内容（支持HTML占位符）")
    private String content;

    @Schema(description = "阿里云短信模板编码")
    private String aliSmsTemplateCode;

    @Schema(description = "公众号模板ID")
    private String wxMpTemplateId;

    @Schema(description = "参数绑定列表（JSON）")
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<BindingItem> bindingList;

    @Schema(description = "租户ID")
    private String tenantId;

    @Data
    @Accessors(chain = true)
    public static class BindingItem implements Serializable {
        private static final long serialVersionUID = 1L;
        @Schema(description = "占位符")
        private String placeholder;
        @Schema(description = "参数标识")
        private String ref;
        @Schema(description = "参数名称")
        private String refName;
    }
}
