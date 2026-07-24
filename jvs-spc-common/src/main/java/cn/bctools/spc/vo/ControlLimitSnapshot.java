package cn.bctools.spc.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 控制限快照（导入数据时计算并保存到检测项）
 */
@Data
@Schema(description = "控制限快照")
public class ControlLimitSnapshot implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "子图名称")
    private String subChartName;

    @Schema(description = "中心线")
    private BigDecimal cl;

    @Schema(description = "上控制限")
    private BigDecimal ucl;

    @Schema(description = "下控制限")
    private BigDecimal lcl;
}
