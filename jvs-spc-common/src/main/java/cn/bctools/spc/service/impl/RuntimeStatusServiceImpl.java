package cn.bctools.spc.service.impl;

import cn.bctools.spc.entity.AbnormalRecord;
import cn.bctools.spc.entity.InspectionItem;
import cn.bctools.spc.enums.AbnormalStatusEnum;
import cn.bctools.spc.model.ChartResult;
import cn.bctools.spc.model.ChartResult.ChartPoint;
import cn.bctools.spc.model.ChartResult.SubChart;
import cn.bctools.spc.service.*;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 运行状态计算服务实现
 * <p>
 * 状态判定逻辑：
 * 1. 异常(ABNORMAL)：存在未处理的异常记录（status=PENDING）
 * 2. 预警(WARNING)：最新数据点未触发判异规则，但接近控制限（落在2σ~3σ区域）
 * 3. 正常(NORMAL)：无异常且无预警
 * </p>
 */
@Slf4j
@Service
@AllArgsConstructor
public class RuntimeStatusServiceImpl implements RuntimeStatusService {

    private final AbnormalRecordService abnormalRecordService;
    private final InspectionItemService inspectionItemService;
    private final ChartService chartService;
    private final FixedControlLimitService fixedControlLimitService;

    @Override
    public String calculateStatus(String inspectionItemId) {
        // 1. 是否存在未处理异常
        long pendingCount = abnormalRecordService.count(Wrappers.<AbnormalRecord>lambdaQuery()
                .eq(AbnormalRecord::getInspectionItemId, inspectionItemId)
                .eq(AbnormalRecord::getStatus, AbnormalStatusEnum.PENDING));
        if (pendingCount > 0) {
            return "ABNORMAL";
        }

        // 2. 判断预警（最新数据点是否接近控制限）
        if (isWarning(inspectionItemId)) {
            return "WARNING";
        }

        return "NORMAL";
    }

    @Override
    public Map<String, String> calculateAllStatus() {
        List<InspectionItem> items = inspectionItemService.list();
        Map<String, String> result = new HashMap<>();
        for (InspectionItem item : items) {
            try {
                result.put(item.getId(), calculateStatus(item.getId()));
            } catch (Exception e) {
                log.warn("计算检测项[{}]状态失败: {}", item.getId(), e.getMessage());
                result.put(item.getId(), "NORMAL");
            }
        }
        return result;
    }

    /**
     * 判断是否预警：最新3个数据点中是否有落入2σ~3σ区域（A区）的
     * A区是接近失控的高风险区域
     */
    private boolean isWarning(String inspectionItemId) {
        try {
            ChartResult chartResult = chartService.generateChart(inspectionItemId);
            if (chartResult == null || chartResult.getSubCharts() == null || chartResult.getSubCharts().isEmpty()) {
                return false;
            }
            SubChart mainChart = chartResult.getSubCharts().get(0);
            List<ChartPoint> points = chartResult.getPoints() != null ? chartResult.getPoints() : mainChart.getDataPoints();
            if (points == null || points.isEmpty()) {
                return false;
            }

            BigDecimal cl = mainChart.getCl();
            BigDecimal ucl = mainChart.getUcl();
            BigDecimal lcl = mainChart.getLcl();
            if (cl == null || ucl == null || lcl == null) {
                return false;
            }

            BigDecimal sigma = ucl.subtract(cl).divide(BigDecimal.valueOf(3), 6, RoundingMode.HALF_UP);
            BigDecimal upper2Sigma = cl.add(sigma.multiply(BigDecimal.valueOf(2)));
            BigDecimal lower2Sigma = cl.subtract(sigma.multiply(BigDecimal.valueOf(2)));

            // 检查最近的几个点（最多5个）是否落入A区（2σ~3σ之间）
            int checkCount = Math.min(5, points.size());
            for (int i = points.size() - checkCount; i < points.size(); i++) {
                ChartPoint p = points.get(i);
                if (p.isAbnormal()) {
                    continue; // 异常点已处理，跳过
                }
                BigDecimal v = p.getValue();
                if (v == null) continue;
                // 落在 2σ~3σ 区域（上A区或下A区）
                if ((v.compareTo(upper2Sigma) > 0 && v.compareTo(ucl) <= 0)
                        || (v.compareTo(lower2Sigma) < 0 && v.compareTo(lcl) >= 0)) {
                    return true;
                }
            }
        } catch (Exception e) {
            log.debug("预警判断失败[{}]: {}", inspectionItemId, e.getMessage());
        }
        return false;
    }
}
