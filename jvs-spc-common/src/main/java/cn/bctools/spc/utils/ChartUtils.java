package cn.bctools.spc.utils;

import cn.bctools.spc.model.ChartResult;
import cn.bctools.spc.vo.ControlLimitSnapshot;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class ChartUtils {

    public static List<ControlLimitSnapshot> getLimitSnapshot(ChartResult chartResult) {
        try {
            if (chartResult.getSubCharts() != null) {
                return chartResult.getSubCharts().stream()
                        .map(sub -> {
                            ControlLimitSnapshot snapshot = new ControlLimitSnapshot();
                            snapshot.setSubChartName(sub.getName());
                            snapshot.setCl(sub.getCl());
                            snapshot.setUcl(sub.getUcl());
                            snapshot.setLcl(sub.getLcl());
                            return snapshot;
                        })
                        .collect(Collectors.toList());
            }
        } catch (Exception e) {
            log.warn("检测项控制限计算失败: {}", e.getMessage());
        }
        return new ArrayList<>();
    }
}
