package cn.bctools.spc.controller;

import cn.bctools.common.utils.R;
import cn.bctools.database.entity.po.BasalPo;
import cn.bctools.spc.dto.AbnormalAnalysisDto;
import cn.bctools.spc.dto.AbnormalConfirmDto;
import cn.bctools.spc.entity.AbnormalHandle;
import cn.bctools.spc.entity.AbnormalRecord;
import cn.bctools.spc.model.AbnormalLevelStatistic;
import cn.bctools.spc.service.AbnormalHandleService;
import cn.bctools.spc.service.AbnormalRecordService;
import cn.bctools.spc.vo.AbnormalDashboardStatsVo;
import cn.bctools.spc.vo.AbnormalRecordVo;
import cn.bctools.spc.vo.AbnormalRuleDistributionVo;
import cn.bctools.spc.vo.AbnormalTrendVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 异常处理中心
 */
@RestController
@RequestMapping("/abnormal")
@AllArgsConstructor
@Tag(name = "异常处理中心")
public class AbnormalController {

    private final AbnormalRecordService abnormalRecordService;
    private final AbnormalHandleService abnormalHandleService;

    @GetMapping("/page")
    @Operation(summary = "异常列表分页查询")
    public R<Page<AbnormalRecordVo>> page(
            Page<AbnormalRecordVo> page,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String productId) {
        return R.ok(abnormalRecordService.queryPage(page, status, productId));
    }

    @GetMapping("/pageByItem/{inspectionItemId}")
    @Operation(summary = "根据检测项ID分页查询异常列表")
    public R<Page<AbnormalRecord>> pageByItem(
            Page<AbnormalRecord> page,
            @PathVariable String inspectionItemId,
            @RequestParam(required = false) String keyword) {
        return R.ok(abnormalRecordService.pageByInspectionItemId(page, inspectionItemId, keyword));
    }

    @GetMapping("/statsByItem/{inspectionItemId}")
    @Operation(summary = "根据检测项ID查询异常统计")
    public R<Map<String, Object>> statsByItem(@PathVariable String inspectionItemId) {
        return R.ok(abnormalRecordService.statsByInspectionItemId(inspectionItemId));
    }

    @GetMapping("/detail/{id}")
    @Operation(summary = "异常详情")
    public R<AbnormalRecord> detail(@PathVariable String id) {
        return R.ok(abnormalRecordService.getById(id));
    }

    @Operation(summary = "查询处理记录")
    @GetMapping("/list/handle/{abnormalRecordId}")
    public R<List<AbnormalHandle>> listHandle(@PathVariable("abnormalRecordId") String abnormalRecordId) {
        List<AbnormalHandle> list = abnormalHandleService
                .list(new LambdaQueryWrapper<AbnormalHandle>()
                .eq(AbnormalHandle::getAbnormalRecordId, abnormalRecordId)
                .orderByDesc(BasalPo::getCreateTime));
        return R.ok(list);
    }

    @PostMapping("/confirm")
    @Operation(summary = "异常确认")
    public R<Boolean> confirm(@Validated @RequestBody AbnormalConfirmDto dto) {
        abnormalRecordService.confirm(dto);
        return R.ok(true);
    }

    @PostMapping("/analysis")
    @Operation(summary = "异常定位")
    public R<Boolean> analysis(@Validated @RequestBody AbnormalAnalysisDto dto) {
        abnormalRecordService.analysis(dto);
        return R.ok(true);
    }

    @PostMapping("/handle")
    @Operation(summary = "异常处理")
    public R<Boolean> handle(@Validated @RequestBody AbnormalHandle dto) {
        abnormalHandleService.save(dto);
        return R.ok(true);
    }

    @PostMapping("/close/{abnormalRecordId}")
    @Operation(summary = "关闭异常工单")
    public R<Boolean> close(@PathVariable String abnormalRecordId) {
        abnormalRecordService.closeAbnormal(abnormalRecordId);
        return R.ok(true);
    }

    @GetMapping("/dashboard/stats")
    @Operation(summary = "看板-指标卡片")
    public R<AbnormalDashboardStatsVo> dashboardStats() {
        return R.ok(abnormalRecordService.dashboardStats());
    }

    @GetMapping("/dashboard/myPending")
    @Operation(summary = "看板-我的待处理列表")
    public R<List<AbnormalRecordVo>> myPendingList() {
        return R.ok(abnormalRecordService.myPendingList());
    }

    @GetMapping("/dashboard/trend")
    @Operation(summary = "看板-异常趋势(近7天)")
    public R<AbnormalTrendVo> trend() {
        return R.ok(abnormalRecordService.trend());
    }

    @GetMapping("/dashboard/levelDistribution")
    @Operation(summary = "看板-等级分布")
    public R<List<AbnormalLevelStatistic>> levelDistribution() {
        return R.ok(abnormalRecordService.levelDistribution());
    }

    @GetMapping("/dashboard/ruleDistribution")
    @Operation(summary = "看板-触发规则分布")
    public R<List<AbnormalRuleDistributionVo>> ruleDistribution() {
        return R.ok(abnormalRecordService.ruleDistribution());
    }
}
