package cn.bctools.spc.chart;

import cn.bctools.spc.entity.InspectionData;
import cn.bctools.spc.enums.DataTypeEnum;
import cn.bctools.spc.model.ChartConfig;
import cn.bctools.spc.model.ChartResult;

import java.util.List;

/**
 * 控制图计算器接口
 * <p>按数据类型自动确定控制图，新增控制图类型只需实现此接口并注册到 {@link ControlChartRegistry}</p>
 */
public interface IControlChartCalculator {

    /**
     * 控制图显示名称
     */
    String getChartName();

    /**
     * 支持的数据类型（一个数据类型只对应一个计算器）
     */
    DataTypeEnum getSupportedDataType();

    /**
     * 计算控制图
     *
     * @param dataList 检测数据列表
     * @param config   图表配置
     * @return 计算结果（含子图列表）
     */
    ChartResult calculate(List<InspectionData> dataList, ChartConfig config);

    /**
     * 是否支持过程能力指数（Cp/Cpk）
     * <p>仅计量型控制图返回 true</p>
     */
    default boolean supportsCapability() {
        return false;
    }
}
