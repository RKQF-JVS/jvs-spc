package cn.bctools.spc.chart;

import cn.bctools.spc.entity.InspectionData;
import cn.bctools.spc.model.ChartConfig;
import cn.bctools.spc.model.ChartResult;

import java.util.List;

public interface ISubChartCalculator {

    ChartResult.SubChart calculate(List<InspectionData> dataList, ChartConfig config);
}
