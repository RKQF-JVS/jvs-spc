package cn.bctools.spc.controller;

import cn.bctools.common.utils.R;
import cn.bctools.spc.entity.FixedControlLimit;
import cn.bctools.spc.entity.InspectionItem;
import cn.bctools.spc.enums.AbnormalRuleEnum;
import cn.bctools.spc.model.ChartResult;
import cn.bctools.spc.service.AbnormalDetectService;
import cn.bctools.spc.service.ChartService;
import cn.bctools.spc.service.FixedControlLimitService;
import cn.bctools.spc.service.InspectionItemService;
import cn.bctools.spc.utils.AbnormalParseUtils;
import cn.bctools.spc.utils.ChartUtils;
import cn.bctools.spc.vo.ControlLimitSnapshot;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 控制图与异常检测
 */
@RestController
@RequestMapping("/chart")
@AllArgsConstructor
@Tag(name = "控制图管理")
public class ChartController {

    private final ChartService chartService;
    private final AbnormalDetectService abnormalDetectService;
    private final InspectionItemService inspectionItemService;
    private final FixedControlLimitService fixedControlLimitService;

    @GetMapping("/generate/{inspectionItemId}")
    @Operation(summary = "生成控制图（含异常标记，支持时间范围筛选）")
    public R<ChartResult> generate(@PathVariable String inspectionItemId,
                                   @RequestParam(required = false)@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
                                   @RequestParam(required = false)@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
                                   @RequestParam(required = false) String timeField) {

        ChartResult result = chartService.generateChart(inspectionItemId, startTime, endTime, timeField);
        // 读取检测项目配置的判异规则
        InspectionItem item = inspectionItemService.getById(inspectionItemId);
        List<AbnormalRuleEnum> ruleCodes = AbnormalParseUtils.parseRuleCodes(item.getAbnormalRules());
        result = abnormalDetectService.detect(inspectionItemId,result, ruleCodes);
        return R.ok(result);
    }
    @PostMapping("/recalculate/limit/{inspectionItemId}")
    @Operation(summary = "重新计算控制限")
    public R<List<ControlLimitSnapshot>> recomputeLimit(@PathVariable String inspectionItemId) {
        ChartResult result = chartService.generateChart(inspectionItemId);
        List<ControlLimitSnapshot> limitSnapshot = ChartUtils.getLimitSnapshot(result);
        inspectionItemService.update(new LambdaUpdateWrapper<InspectionItem>().eq(InspectionItem::getId,inspectionItemId)
                .set(InspectionItem::getControlLimits, JSONUtil.toJsonStr(limitSnapshot)));
        return R.ok(limitSnapshot);
    }

    @PostMapping("/limit/fix/{inspectionItemId}")
    @Operation(summary = "固化控制限（基于当前数据计算结果）")
    public R<Boolean> fixLimits(@PathVariable String inspectionItemId) {
        fixedControlLimitService.fixLimits(inspectionItemId);

        return R.ok(true);
    }

    @PostMapping("/limit/unfix/{inspectionItemId}")
    @Operation(summary = "解除固化控制限")
    public R<Boolean> unfixLimits(@PathVariable String inspectionItemId) {
        fixedControlLimitService.unfixLimits(inspectionItemId);
        return R.ok(true);
    }

    @PostMapping("/limit/manual-fix/{inspectionItemId}")
    @Operation(summary = "手动固化控制限（用户指定UCL/CL/LCL）")
    public R<Boolean> manualFixLimits(@PathVariable String inspectionItemId,
                                      @RequestBody List<FixedControlLimit> limits) {
        fixedControlLimitService.manualFixLimits(inspectionItemId, limits);
        return R.ok(true);
    }

    @GetMapping("/limit/status/{inspectionItemId}")
    @Operation(summary = "查询固化状态与固化值")
    public R<List<FixedControlLimit>> limitStatus(@PathVariable String inspectionItemId) {
        List<FixedControlLimit> byInspectionItem = fixedControlLimitService.getByInspectionItem(inspectionItemId);
        return R.ok(byInspectionItem);
    }
}
