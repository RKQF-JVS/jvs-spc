package cn.bctools.spc.chart.constant;

import cn.bctools.spc.entity.InspectionData;
import cn.bctools.spc.model.ChartResult.ChartPoint;
import com.alibaba.fastjson2.JSON;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * 控制图计算工具类
 */
public final class ChartCalcUtils {

    private static final int SCALE = ChartConstants.CALC_SCALE;

    private ChartCalcUtils() {
    }

    /**
     * 从 InspectionData 解析样本值列表（计量型）
     */
    public static List<BigDecimal> parseValues(InspectionData data) {
        if (data.getValuesJson() == null || data.getValuesJson().isEmpty()) {
            return new ArrayList<>();
        }
        return JSON.parseArray(data.getValuesJson(), BigDecimal.class);
    }

    /**
     * 计算平均值
     */
    public static BigDecimal mean(List<BigDecimal> values) {
        if (values.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal sum = values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(values.size()), SCALE, RoundingMode.HALF_UP);
    }

    /**
     * 计算极差（最大值-最小值）
     */
    public static BigDecimal range(List<BigDecimal> values) {
        if (values.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal max = values.stream().reduce(BigDecimal::max).orElse(BigDecimal.ZERO);
        BigDecimal min = values.stream().reduce(BigDecimal::min).orElse(BigDecimal.ZERO);
        return max.subtract(min);
    }

    /**
     * 计算标准差（总体标准差，除以N）
     */
    public static BigDecimal stdDev(List<BigDecimal> values) {
        if (values.size() < 2) {
            return BigDecimal.ZERO;
        }
        BigDecimal mean = mean(values);
        double sumSq = values.stream()
                .mapToDouble(v -> Math.pow(v.subtract(mean).doubleValue(), 2))
                .sum();
        return BigDecimal.valueOf(Math.sqrt(sumSq / values.size()))
                .setScale(SCALE, RoundingMode.HALF_UP);
    }

    /**
     * 计算样本标准差（除以 n-1，用于 Xbar-S 图）
     */
    public static BigDecimal sampleStdDev(List<BigDecimal> values) {
        if (values.size() < 2) {
            return BigDecimal.ZERO;
        }
        BigDecimal mean = mean(values);
        double sumSq = values.stream()
                .mapToDouble(v -> Math.pow(v.subtract(mean).doubleValue(), 2))
                .sum();
        return BigDecimal.valueOf(Math.sqrt(sumSq / (values.size() - 1)))
                .setScale(SCALE, RoundingMode.HALF_UP);
    }

    /**
     * 创建数据点
     */
    public static ChartPoint createPoint(int index, BigDecimal value) {
        ChartPoint point = new ChartPoint();
        point.setIndex(index);
        point.setValue(value);
        point.setAbnormal(false);
        point.setViolatedRules(new ArrayList<>());
        return point;
    }

    /**
     * 创建带原始值的点
     */
    public static ChartPoint createPoint(int index, BigDecimal value, List<BigDecimal> rawValues) {
        ChartPoint point = createPoint(index, value);
        point.setRawValues(rawValues);
        return point;
    }

    /**
     * 将样本值列表序列化为 JSON 字符串
     */
    public static String toJsonValues(List<BigDecimal> values) {
        if (values == null || values.isEmpty()) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(values.get(i).toPlainString());
        }
        return sb.append("]").toString();
    }

    /**
     * 取较大值（不为null时）
     */
    public static BigDecimal max(BigDecimal a, BigDecimal b) {
        if (a == null) return b;
        if (b == null) return a;
        return a.compareTo(b) >= 0 ? a : b;
    }

    /**
     * 取较小值（不为null时）
     */
    public static BigDecimal min(BigDecimal a, BigDecimal b) {
        if (a == null) return b;
        if (b == null) return a;
        return a.compareTo(b) <= 0 ? a : b;
    }
}
