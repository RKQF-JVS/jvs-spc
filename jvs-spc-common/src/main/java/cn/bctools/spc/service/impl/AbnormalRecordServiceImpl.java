package cn.bctools.spc.service.impl;

import cn.bctools.common.exception.BusinessException;
import cn.bctools.spc.dto.AbnormalAnalysisDto;
import cn.bctools.spc.dto.AbnormalConfirmDto;
import cn.bctools.spc.entity.AbnormalRecord;
import cn.bctools.spc.enums.AbnormalRuleEnum;
import cn.bctools.spc.enums.AbnormalStatusEnum;
import cn.bctools.spc.mapper.AbnormalRecordMapper;
import cn.bctools.spc.model.AbnormalAffectScope;
import cn.bctools.spc.model.AbnormalLevelStatistic;
import cn.bctools.spc.model.AbnormalRootCause;
import cn.bctools.spc.model.ViolatedRule;
import cn.bctools.spc.service.AbnormalHandleService;
import cn.bctools.spc.service.AbnormalRecordService;
import cn.bctools.spc.vo.AbnormalDashboardStatsVo;
import cn.bctools.spc.vo.AbnormalRecordVo;
import cn.bctools.spc.vo.AbnormalRuleDistributionVo;
import cn.bctools.spc.vo.AbnormalTrendVo;
import cn.bctools.web.utils.UserCurrentUtils;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 异常记录服务实现
 */
@Slf4j
@Service
@AllArgsConstructor
public class AbnormalRecordServiceImpl extends ServiceImpl<AbnormalRecordMapper, AbnormalRecord> implements AbnormalRecordService {

    private final AbnormalHandleService abnormalHandleService;

    @Override
    public Page<AbnormalRecordVo> queryPage(Page<AbnormalRecordVo> page, String status, String productId) {
        IPage<AbnormalRecordVo> result = baseMapper.queryPageWithNames(page, status, productId);
        Page<AbnormalRecordVo> resultPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        resultPage.setRecords(result.getRecords());
        return resultPage;
    }

    @Override
    public Page<AbnormalRecord> pageByInspectionItemId(Page<AbnormalRecord> page, String inspectionItemId, String keyword) {
        return page(page, Wrappers.<AbnormalRecord>lambdaQuery()
                .eq(AbnormalRecord::getInspectionItemId, inspectionItemId)
                .and(StrUtil.isNotBlank(keyword), w -> w
                        .like(AbnormalRecord::getCode, keyword)
                        .or().like(AbnormalRecord::getHandlerName, keyword)
                        .or().apply("abnormal_rules LIKE {0}", "%" + keyword + "%"))
                .orderByDesc(AbnormalRecord::getCreateTime));
    }

    @Override
    public Map<String, Object> statsByInspectionItemId(String inspectionItemId) {
        // 待处理数（PENDING + ANALYSIS）
        long pending = count(Wrappers.<AbnormalRecord>lambdaQuery()
                .eq(AbnormalRecord::getInspectionItemId, inspectionItemId)
                .in(AbnormalRecord::getStatus, AbnormalStatusEnum.PENDING, AbnormalStatusEnum.ANALYSIS));
        // 处理中数
        long processing = count(Wrappers.<AbnormalRecord>lambdaQuery()
                .eq(AbnormalRecord::getInspectionItemId, inspectionItemId)
                .eq(AbnormalRecord::getStatus, AbnormalStatusEnum.PROCESSING));
        // 已关闭数
        long closed = count(Wrappers.<AbnormalRecord>lambdaQuery()
                .eq(AbnormalRecord::getInspectionItemId, inspectionItemId)
                .eq(AbnormalRecord::getStatus, AbnormalStatusEnum.CLOSED));
        long total = pending + processing + closed;
        double closeRate = total > 0 ? Math.round((closed * 100.0 / total) * 10) / 10.0 : 0.0;
        // 本月新增
        LocalDateTime monthStart = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        long monthlyNew = count(Wrappers.<AbnormalRecord>lambdaQuery()
                .eq(AbnormalRecord::getInspectionItemId, inspectionItemId)
                .ge(AbnormalRecord::getCreateTime, monthStart));

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("pending", pending);
        stats.put("processing", processing);
        stats.put("closedRate", closeRate + "%");
        stats.put("monthlyNew", monthlyNew);
        return stats;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirm(AbnormalConfirmDto dto) {
        AbnormalRecord record = getById(dto.getAbnormalRecordId());
        if (record == null) {
            throw new BusinessException("异常记录不存在");
        }
        if (record.getStatus() != AbnormalStatusEnum.PENDING) {
            throw new BusinessException("当前状态不允许确认");
        }

        record.setValidAbnormal(dto.getValidAbnormal());
        record.setConfirmDesc(dto.getConfirmDesc());
        record.setConfirmUserId(UserCurrentUtils.getUserId());
        record.setConfirmUserName(UserCurrentUtils.getRealName());
        record.setConfirmTime(LocalDateTime.now());

        record.setHandlerId(dto.getHandlerId());
        record.setHandlerName(dto.getHandlerName());
        record.setPlanFinishTime(dto.getPlanFinishTime());

        // 如果无效异常，直接关闭
        if (Boolean.FALSE.equals(dto.getValidAbnormal())) {
            record.setStatus(AbnormalStatusEnum.CLOSED);
        } else {
            // 有效异常，进入定位中
            record.setStatus(AbnormalStatusEnum.ANALYSIS);
        }

        updateById(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void analysis(AbnormalAnalysisDto dto) {
        AbnormalRecord record = getById(dto.getAbnormalRecordId());
        if (record == null) {
            throw new BusinessException("异常记录不存在");
        }
        if (record.getStatus() != AbnormalStatusEnum.ANALYSIS) {
            throw new BusinessException("当前状态不允许异常定位");
        }
        AbnormalRootCause abnormalRootCause = new AbnormalRootCause();
        abnormalRootCause.setAnalysis(dto.getRootCauseAnalysis())
                .setRootCause(dto.getRootCause());
        record.setRootCause(abnormalRootCause);

        AbnormalAffectScope abnormalAffectScope = new AbnormalAffectScope();
        abnormalAffectScope.setScope(dto.getAffectScope())
                .setCount(dto.getAffectProductCount())
                .setStart(dto.getAffectStartTime())
                .setEnd(dto.getAffectEndTime());
        record.setAffectScope(abnormalAffectScope);
        record.setAffectProduction(dto.getAffectProduction());
        record.setTakenTempMeasure(dto.getTakenTempMeasure());
        record.setTempMeasure(dto.getTempMeasure());
        if (dto.getAbnormalLevel() != null) {
            record.setAbnormalLevel(dto.getAbnormalLevel());
        }
        record.setStatus(AbnormalStatusEnum.PROCESSING);

        updateById( record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeAbnormal(String abnormalRecordId) {
        AbnormalRecord record = getById(abnormalRecordId);
        if (record == null) {
            throw new BusinessException("异常记录不存在");
        }
        if (record.getStatus() == AbnormalStatusEnum.CLOSED) {
            throw new BusinessException("异常工单已关闭");
        }
        record.setStatus(AbnormalStatusEnum.CLOSED);
        updateById(record);
    }

    @Override
    public AbnormalDashboardStatsVo dashboardStats() {
        String userId = getCurrentUserId();

        long pending = count(Wrappers.<AbnormalRecord>lambdaQuery()
                .eq(AbnormalRecord::getHandlerId, userId)
                .eq(AbnormalRecord::getStatus, AbnormalStatusEnum.PENDING));
        long analysis = count(Wrappers.<AbnormalRecord>lambdaQuery()
                .eq(AbnormalRecord::getHandlerId, userId)
                .eq(AbnormalRecord::getStatus, AbnormalStatusEnum.ANALYSIS));
        long processing = count(Wrappers.<AbnormalRecord>lambdaQuery()
                .eq(AbnormalRecord::getHandlerId, userId)
                .eq(AbnormalRecord::getStatus, AbnormalStatusEnum.PROCESSING));

        long pendingTotal = pending + analysis;

        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        long pendingToday = count(Wrappers.<AbnormalRecord>lambdaQuery()
                .eq(AbnormalRecord::getHandlerId, userId)
                .in(AbnormalRecord::getStatus, AbnormalStatusEnum.PENDING, AbnormalStatusEnum.ANALYSIS)
                .ge(AbnormalRecord::getCreateTime, todayStart));

        long closedToday = count(Wrappers.<AbnormalRecord>lambdaQuery()
                .eq(AbnormalRecord::getHandlerId, userId)
                .eq(AbnormalRecord::getStatus, AbnormalStatusEnum.CLOSED)
                .ge(AbnormalRecord::getUpdateTime, todayStart));

        long activeCount = pendingTotal + processing + closedToday;
        double closeRate = activeCount > 0 ? (closedToday * 100.0) / activeCount : 100.0;

        AbnormalDashboardStatsVo vo = new AbnormalDashboardStatsVo();
        vo.setPending(pendingTotal);
        vo.setPendingToday(pendingToday);
        vo.setProcessing(processing);
        vo.setClosedToday(closedToday);
        vo.setCloseRate(Math.round(closeRate * 10) / 10.0);
        return vo;
    }

    @Override
    public List<AbnormalRecordVo> myPendingList() {
        return baseMapper.selectMyPendingList(getCurrentUserId());
    }

    @Override
    public AbnormalTrendVo trend() {
        String userId = getCurrentUserId();
        List<String> dates = new ArrayList<>();
        List<Long> newCountList = new ArrayList<>();
        List<Long> closedCountList = new ArrayList<>();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        for (int i = 6; i >= 0; i--) {
            LocalDateTime day = LocalDateTime.now().minusDays(i);
            dates.add(day.format(formatter));

            LocalDateTime start = day.withHour(0).withMinute(0).withSecond(0).withNano(0);
            LocalDateTime end = day.withHour(23).withMinute(59).withSecond(59).withNano(999999999);

            long newCnt = count(Wrappers.<AbnormalRecord>lambdaQuery()
                    .eq(AbnormalRecord::getHandlerId, userId)
                    .ge(AbnormalRecord::getCreateTime, start)
                    .le(AbnormalRecord::getCreateTime, end));
            newCountList.add(newCnt);

            long closedCnt = count(Wrappers.<AbnormalRecord>lambdaQuery()
                    .eq(AbnormalRecord::getHandlerId, userId)
                    .eq(AbnormalRecord::getStatus, AbnormalStatusEnum.CLOSED)
                    .ge(AbnormalRecord::getUpdateTime, start)
                    .le(AbnormalRecord::getUpdateTime, end));
            closedCountList.add(closedCnt);
        }
        return new AbnormalTrendVo(dates, newCountList, closedCountList);
    }

    @Override
    public List<AbnormalRuleDistributionVo> ruleDistribution() {
        String userId = getCurrentUserId();

        List<AbnormalRecord> allRecords = list(Wrappers.<AbnormalRecord>lambdaQuery()
                .eq(AbnormalRecord::getHandlerId, userId)
                .select(AbnormalRecord::getAbnormalRules));

        Map<AbnormalRuleEnum, Long> ruleMap = allRecords.stream()
                .map(AbnormalRecord::getAbnormalRules)
                .filter(CollectionUtil::isNotEmpty)
                .flatMap(Collection::stream)
                .collect(Collectors.groupingBy(ViolatedRule::getRuleCode, Collectors.counting()));

        return ruleMap.entrySet().stream()
                .sorted(Map.Entry.<AbnormalRuleEnum, Long>comparingByValue().reversed())
                .limit(8)
                .map(entry -> new AbnormalRuleDistributionVo(entry.getKey().getCode(), entry.getValue()))
                .collect(Collectors.toList());
    }

    /**
     * 获取当前登录用户ID
     */
    private String getCurrentUserId() {
        String userId = UserCurrentUtils.getUserId();
        return StrUtil.isBlank(userId) ? "1" : userId;
    }

    @Override
    public List<AbnormalLevelStatistic> levelDistribution() {
        return baseMapper.statisticLevelCount(getCurrentUserId());
    }
}
