package cn.bctools.spc.entity;

import cn.bctools.database.entity.po.BasalPo;
import cn.bctools.spc.model.Attachment;
import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.Fastjson2TypeHandler;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 异常处理记录实体
 */
@Data
@Accessors(chain = true)
@TableName(value = "spc_abnormal_handle",autoResultMap = true)
public class AbnormalHandle extends BasalPo implements Serializable {

    @Serial
    private static final long serialVersionUID = 5333432896339816698L;

    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    @Schema(description = "主键")
    private String id;

    @Schema(description = "异常记录ID")
    @NotBlank(message = "异常记录ID不能为空")
    private String abnormalRecordId;

    @Schema(description = "处理措施")
    private String handleMeasure;

    @Schema(description = "附件")
    @TableField(value = "attachments",typeHandler = Fastjson2TypeHandler.class)
    private List<Attachment> attachments;

    @Schema(description = "处理时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime handleTime;

    @Schema(description = "删除标识")
    @TableLogic
    private Boolean delFlag;

    @Schema(description = "租户ID")
    private String tenantId;
}
