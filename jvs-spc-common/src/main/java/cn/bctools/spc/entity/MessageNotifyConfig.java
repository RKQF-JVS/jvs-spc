package cn.bctools.spc.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 检测项消息通知配置（关联消息模板 + 接收人 + 触发条件）
 */
@Data
@Accessors(chain = true)
public class MessageNotifyConfig implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "消息模板ID")
    private String templateId;

    @Schema(description = "消息模板名称（冗余展示）")
    private String templateName;

    @Schema(description = "消息类型")
    private String messageType;

    @Schema(description = "触发条件：ABNORMAL-异常时, FIXED-控制限固化时, MANUAL-手动")
    private String triggerCondition;

    @Schema(description = "接收人列表")
    private List<Receiver> receivers;

    @Schema(description = "是否启用")
    private Boolean enabled;

    @Schema(description = "租户ID")
    private String tenantId;

    @Data
    @Accessors(chain = true)
    public static class Receiver implements Serializable {
        private static final long serialVersionUID = 1L;
        @Schema(description = "成员ID")
        private String id;
        @Schema(description = "成员名称")
        private String name;
        @Schema(description = "成员类型：user/role/dept")
        private String type;
    }
}
