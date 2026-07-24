package cn.bctools.spc.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 异常确认 DTO
 */
@Data
@Schema(description = "异常确认")
public class AbnormalConfirmDto {

    @Schema(description = "异常记录ID")
    @NotBlank(message = "异常记录ID不能为空")
    private String abnormalRecordId;

    @Schema(description = "是否有效异常")
    private Boolean validAbnormal;

    @Schema(description = "处理人ID")
    @NotBlank(message = "处理人不能为空")
    private String handlerId;

    @Schema(description = "处理人名称")
    @NotBlank(message = "处理人不能为空")
    private String handlerName;

    @Schema(description = "计划完成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime planFinishTime;

    @Schema(description = "确认说明")
    private String confirmDesc;
}
