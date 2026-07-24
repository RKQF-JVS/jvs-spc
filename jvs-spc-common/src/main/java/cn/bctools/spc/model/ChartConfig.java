package cn.bctools.spc.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 控制图计算配置
 */
@Data
@Schema(description = "控制图计算配置")
public class ChartConfig {

    @Schema(description = "规格上限")
    private BigDecimal usl;

    @Schema(description = "规格下限")
    private BigDecimal lsl;

    @Schema(description = "目标值")
    private BigDecimal targetValue;

    @Schema(description = "CPK目标值")
    private BigDecimal cpkTarget;

    @Schema(description = "每组样本量")
    private Integer sampleSize;
}
