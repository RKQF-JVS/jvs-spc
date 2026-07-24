package cn.bctools.spc.chart.constant;

import cn.bctools.spc.model.ChartResult.Capability;
import cn.bctools.spc.model.ChartConfig;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 过程能力指数（Cp/Cpk）计算器
 * <p>仅计量型使用</p>
 */
public final class CapabilityCalculator {

    private static final int SCALE = 4;

    private CapabilityCalculator() {
    }

    /**
     * 计算过程能力
     *
     * @param sigma         标准差
     * @param mean          均值
     * @param config        图表配置（含USL/LSL）
     * @return 能力指标，数据不足返回null
     */
    public static Capability calculate(BigDecimal sigma, BigDecimal mean, ChartConfig config) {
        return calculate(sigma, mean, config, null);
    }

    /**
     * 计算过程能力（含极差/最值/PPM）
     *
     * @param sigma         标准差
     * @param mean          均值
     * @param config        图表配置（含USL/LSL）
     * @param allRawValues  所有原始测量值（用于计算极差/最值/PPM），可为null
     * @return 能力指标，数据不足返回null
     */
    public static Capability calculate(BigDecimal sigma, BigDecimal mean, ChartConfig config, List<BigDecimal> allRawValues) {
        if (sigma == null || sigma.compareTo(BigDecimal.ZERO) == 0
                || config.getUsl() == null || config.getLsl() == null) {
            // 即使无规格限，也计算极差/最值
            if (allRawValues != null && !allRawValues.isEmpty()) {
                Capability cap = new Capability();
                cap.setSigma(sigma);
                cap.setMean(mean);
                fillStats(cap, allRawValues);
                return cap;
            }
            return null;
        }
        Capability cap = new Capability();
        cap.setSigma(sigma);
        cap.setMean(mean);
        cap.setUsl(config.getUsl());
        cap.setLsl(config.getLsl());

        // Cp = (USL - LSL) / (6 × σ)
        BigDecimal cp = config.getUsl().subtract(config.getLsl())
                .divide(sigma.multiply(BigDecimal.valueOf(6)), SCALE, RoundingMode.HALF_UP);
        cap.setCp(cp);

        // Cpk = min[(USL - μ) / (3σ), (μ - LSL) / (3σ)]
        BigDecimal cpu = config.getUsl().subtract(mean)
                .divide(sigma.multiply(BigDecimal.valueOf(3)), SCALE, RoundingMode.HALF_UP);
        BigDecimal cpl = mean.subtract(config.getLsl())
                .divide(sigma.multiply(BigDecimal.valueOf(3)), SCALE, RoundingMode.HALF_UP);
        cap.setCpk(cpu.min(cpl));

        // 极差/最值/PPM
        if (allRawValues != null && !allRawValues.isEmpty()) {
            fillStats(cap, allRawValues);
            // PPM = P(x < LSL 或 x > USL) × 1,000,000
            // 正态分布：P = Φ((LSL-μ)/σ) + (1 - Φ((USL-μ)/σ))
            BigDecimal zLsl = config.getLsl().subtract(mean).divide(sigma, SCALE, RoundingMode.HALF_UP);
            BigDecimal zUsl = config.getUsl().subtract(mean).divide(sigma, SCALE, RoundingMode.HALF_UP);
            double pBelow = normalCdf(zLsl.doubleValue());
            double pAbove = 1 - normalCdf(zUsl.doubleValue());
            long ppm = Math.round((pBelow + pAbove) * ChartConstants.PPM_CONVERSION_FACTOR);
            cap.setPpm(ppm);
        }

        return cap;
    }

    /** 填充极差、最大值、最小值 */
    private static void fillStats(Capability cap, List<BigDecimal> values) {
        BigDecimal max = values.stream().max(BigDecimal::compareTo).orElse(null);
        BigDecimal min = values.stream().min(BigDecimal::compareTo).orElse(null);
        cap.setMaxValue(max);
        cap.setMinValue(min);
        if (max != null && min != null) {
            cap.setRangeValue(max.subtract(min));
        }
    }

    /** 标准正态分布累积分布函数 Φ(z) */
    private static double normalCdf(double z) {
        return 0.5 * (1 + erf(z / Math.sqrt(2)));
    }

    /** 误差函数近似计算（Abramowitz & Stegun 7.1.26） */
    private static double erf(double x) {
        double t = 1.0 / (1.0 + 0.3275911 * Math.abs(x));
        double poly = t * (0.254829592 + t * (-0.284496736 + t * (1.421413741 + t * (-1.453152027 + t * 1.061405429))));
        double result = 1 - poly * Math.exp(-x * x);
        return x >= 0 ? result : -result;
    }
}
