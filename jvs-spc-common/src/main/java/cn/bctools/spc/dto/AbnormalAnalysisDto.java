package cn.bctools.spc.dto;

import cn.bctools.spc.enums.AbnormalLevelEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 异常定位 DTO
 */
@Data
@Schema(description = "异常定位")
public class AbnormalAnalysisDto implements Serializable {

    @Serial
    private static final long serialVersionUID = -5979437125242559757L;

    @Schema(description = "异常记录ID")
    @NotBlank(message = "异常记录ID不能为空")
    private String abnormalRecordId;

    @Schema(description = "是否采取临时措施")
    private Boolean takenTempMeasure = Boolean.FALSE;

    @Schema(description = "临时措施")
    private String tempMeasure;

    @Schema(description = "是否影响生产")
    private Boolean affectProduction;

    @Schema(description = "根本原因")
    private String rootCause;

    @Schema(description = "根本原因分析内容")
    private String rootCauseAnalysis;

    @Schema(description = "影响范围")
    private String affectScope;

    @Schema(description = "影响产品数")
    private Integer affectProductCount;

    @Schema(description = "影响时间段-开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime affectStartTime;

    @Schema(description = "影响时间段-结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime affectEndTime;

    @Schema(description = "异常等级")
    private AbnormalLevelEnum abnormalLevel;
}
