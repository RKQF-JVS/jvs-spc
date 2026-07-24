package cn.bctools.spc.model;

import cn.bctools.spc.enums.DataTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 控制图计算结果（统一输出模型）
 */
@Data
@Schema(description = "控制图计算结果")
public class ChartResult {

    @Schema(description = "数据类型")
    private DataTypeEnum dataType;

    @Schema(description = "子图列表")
    private List<SubChart> subCharts;

    @Schema(description = "过程能力指标（仅计量型）")
    private Capability capability;

    @Schema(description = "数据点列表")
    private List<ChartPoint> points;

    /**
     * 子图
     */
    @Data
    @Schema(description = "子图")
    public static class SubChart {
        @Schema(description = "子图名称")
        private String name;
        @Schema(description = "中心线")
        private BigDecimal cl;
        @Schema(description = "上控制限")
        private BigDecimal ucl;
        @Schema(description = "下控制限")
        private BigDecimal lcl;
        @Schema(description = "规格上限")
        private BigDecimal usl;
        @Schema(description = "规格下限")
        private BigDecimal lsl;
        @Schema(description = "子图数据点")
        private List<ChartPoint> dataPoints;
    }

    /**
     * 数据点
     */
    @Data
    @Schema(description = "控制图数据点")
    public static class ChartPoint {
        @Schema(description = "序号")
        private Integer index;
        @Schema(description = "统计值")
        private BigDecimal value;
        @Schema(description = "原始样本值")
        private List<BigDecimal> rawValues;
        @Schema(description = "所在区域：A/B/C/OUTER")
        private String zone;
        @Schema(description = "是否异常")
        private boolean abnormal;
        @Schema(description = "违反的规则列表")
        private List<ViolatedRule> violatedRules;
    }

    /**
     * 过程能力指标
     */
    @Data
    @Schema(description = "过程能力指标")
    public static class Capability {
        @Schema(description = "Cp")
        private BigDecimal cp;
        @Schema(description = "Cpk")
        private BigDecimal cpk;
        @Schema(description = "标准差")
        private BigDecimal sigma;
        @Schema(description = "均值")
        private BigDecimal mean;
        @Schema(description = "规格上限")
        private BigDecimal usl;
        @Schema(description = "规格下限")
        private BigDecimal lsl;
        @Schema(description = "最大值")
        private BigDecimal maxValue;
        @Schema(description = "最小值")
        private BigDecimal minValue;
        @Schema(description = "极差（最大值-最小值）")
        private BigDecimal rangeValue;
        @Schema(description = "预估不良率（PPM）")
        private Long ppm;
    }
}
