package cn.bctools.spc.service.impl;

import cn.bctools.common.exception.BusinessException;
import cn.bctools.spc.entity.AbnormalRecord;
import cn.bctools.spc.entity.FixedControlLimit;
import cn.bctools.spc.entity.InspectionData;
import cn.bctools.spc.entity.InspectionItem;
import cn.bctools.spc.enums.AbnormalLevelEnum;
import cn.bctools.spc.enums.AbnormalRuleEnum;
import cn.bctools.spc.enums.AbnormalStatusEnum;
import cn.bctools.spc.enums.InspectionStatusEnum;
import cn.bctools.spc.model.ChartResult;
import cn.bctools.spc.model.ChartResult.ChartPoint;
import cn.bctools.spc.model.ChartResult.SubChart;
import cn.bctools.spc.model.ViolatedRule;
import cn.bctools.spc.rule.AbnormalRuleRegistry;
import cn.bctools.spc.service.*;
import cn.bctools.spc.utils.AbnormalParseUtils;
import cn.bctools.spc.utils.ChartUtils;
import cn.bctools.spc.vo.ControlLimitSnapshot;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 异常检测服务实现
 * <p>串联控制图计算 → 判异规则执行 → 异常记录生成</p>
 */
@Slf4j
@Service
@AllArgsConstructor
public class AbnormalDetectServiceImpl implements AbnormalDetectService {

    private final ChartService chartService;
    private final AbnormalRuleRegistry ruleRegistry;
    private final AbnormalRecordService abnormalRecordService;
    private final InspectionItemService inspectionItemService;
    private final InspectionDataService inspectionDataService;
    private final MessageNotifyService messageNotifyService;
    private final FixedControlLimitService fixedControlLimitService;

    @Override
    public ChartResult detect(String inspectionItemId,ChartResult chartResult, List<AbnormalRuleEnum> ruleCodes) {
        if (chartResult == null || chartResult.getSubCharts() == null || chartResult.getSubCharts().isEmpty()) {
            return chartResult;
        }
        // 对第一个子图（主图）的数据点执行判异
        SubChart mainChart = chartResult.getSubCharts().get(0);
        List<ChartPoint> points = mainChart.getDataPoints();
        if (points == null || points.isEmpty()) {
            return chartResult;
        }

        FixedControlLimit fixedControlLimit = fixedControlLimitService
                .getOne(new LambdaQueryWrapper<FixedControlLimit>()
                        .eq(FixedControlLimit::getInspectionItemId, inspectionItemId)
                        .eq(FixedControlLimit::getSubChartName, mainChart.getName()));

        // 计算sigma（用主图的CL和UCL反推：sigma ≈ (UCL - CL) / 3）
        BigDecimal cl = fixedControlLimit==null?mainChart.getCl():fixedControlLimit.getCl();
        BigDecimal ucl = fixedControlLimit==null?mainChart.getUcl():fixedControlLimit.getUcl();
        BigDecimal sigma = (cl != null && ucl != null)
                ? ucl.subtract(cl).divide(BigDecimal.valueOf(3), 6, RoundingMode.HALF_UP)
                : BigDecimal.ONE;

        // 执行判异规则
        ruleRegistry.execute(points, ruleCodes, cl, sigma);

        // 同步标记到ChartResult的points
        chartResult.setPoints(points);
        return chartResult;
    }

    @Override
    public boolean detectForNewData(String inspectionItemId, List<InspectionData> newDataList) {

        // 1. 获取检测项目
        InspectionItem item = inspectionItemService.getById(inspectionItemId);
        if (item == null) {
            throw new BusinessException("检测项目不存在");
        }

        // 2. 生成控制图并判异
        ChartResult chartResult = chartService.generateChart(item,newDataList);

        List<AbnormalRuleEnum> ruleCodes = AbnormalParseUtils.parseRuleCodes(item.getAbnormalRules());

        chartResult = detect(inspectionItemId,chartResult, ruleCodes);


        InspectionStatusEnum inspectionStatus = InspectionStatusEnum.NORMAL;

        if(item.getFixedLimitIs()){
            // 4. 收集新数据中的异常点
            SubChart mainChart = chartResult.getSubCharts().get(0);

            List<ChartPoint> points = chartResult.getPoints();
            List<ChartPoint> newAbnormalPoints = new ArrayList<>();
            String firstAbnormalDataId = null;

            for (int i = 0; i < newDataList.size() && i < points.size(); i++) {
                InspectionData data = newDataList.get(i);
                ChartPoint point = points.get(i);
                if (point.isAbnormal()) {
                    newAbnormalPoints.add(point);
                    if (firstAbnormalDataId == null) {
                        firstAbnormalDataId = data.getId();
                    }
                }
            }

            if (newAbnormalPoints.isEmpty()) {
                return false;
            }

            inspectionStatus = InspectionStatusEnum.ABNORMAL;

            // 5. 多个异常点合并为一条记录
            Set<ViolatedRule> allRules = new HashSet<>();
            for (ChartPoint p : newAbnormalPoints) {
                if (p.getViolatedRules() != null) {
                    allRules.addAll(p.getViolatedRules());
                }
            }

            AbnormalRecord record = new AbnormalRecord();
            record.setCode(generateAbnormalCode());
            record.setInspectionItemId(inspectionItemId);
            record.setInspectionDataId(firstAbnormalDataId);
            record.setAbnormalTime(LocalDateTime.now());
            record.setAbnormalLevel(AbnormalLevelEnum.p5);
            // 异常值取第一个异常点的值
            record.setAbnormalValue(newAbnormalPoints.get(0).getValue());
            record.setAbnormalRules(new ArrayList<>(allRules));

            record.setCl(mainChart.getCl());
            record.setUcl(mainChart.getUcl());
            record.setLcl(mainChart.getLcl());

            record.setUsl(item.getUsl());
            record.setLsl(item.getLsl());
            record.setStatus(AbnormalStatusEnum.PENDING);
            record.setOwner(item.getOwner());

            abnormalRecordService.save(record);
            log.info("检测项目[{}]新数据异常检测完成，合并{}个异常点为1条记录", inspectionItemId, newAbnormalPoints.size());

            // 发送异常通知
            Map<String, Object> params = new HashMap<>();
            params.put("itemName", item.getName());
            params.put("abnormalValue", newAbnormalPoints.get(0).getValue());
            params.put("occurTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            String collect = allRules.stream().map(ViolatedRule::getRuleCode).map(AbnormalRuleEnum::getCode).collect(Collectors.joining(";"));
            params.put("ruleName", collect);
            messageNotifyService.notifyAbnormal(inspectionItemId, params);
        }

        if(InspectionStatusEnum.NORMAL.equals(inspectionStatus)){
            boolean warning = isWarning(chartResult);
            if(warning){
                inspectionStatus = InspectionStatusEnum.WARNING;
            }
        }

        List<ControlLimitSnapshot> controlLimits = ChartUtils.getLimitSnapshot(chartResult);

        LambdaUpdateWrapper<InspectionItem> updateWrapper = new LambdaUpdateWrapper<InspectionItem>()
                .eq(InspectionItem::getId, inspectionItemId)
                .set(InspectionItem::getRuntimeStatus, inspectionStatus)
                .set(InspectionItem::getControlLimits, JSON.toJSONString(controlLimits));

        inspectionItemService.update(updateWrapper);

        return true;
    }

    /**
     * 判断是否预警：最新3个数据点中是否有落入2σ~3σ区域（A区）的
     * A区是接近失控的高风险区域
     */
    private boolean isWarning(ChartResult chartResult) {
        try {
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
            log.debug("预警判断失败: {}", e.getMessage());
        }
        return false;
    }



    /**
     * 生成异常编号：ABN + yyyyMMddHHmmss + 3位随机数
     */
    private String generateAbnormalCode() {
        return "ABN" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%03d", (int) (Math.random() * 1000));
    }
}
