package cn.bctools.spc.rule.impl;

import cn.bctools.spc.enums.AbnormalRuleEnum;
import cn.bctools.spc.model.ChartResult.ChartPoint;
import cn.bctools.spc.rule.IAbnormalRule;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 规则3：连续6点递增或递减（存在持续趋势）
 */
@Component
public class Rule3Trend implements IAbnormalRule {

    private static final int CONSECUTIVE_COUNT = 6;

    @Override
    public AbnormalRuleEnum getRuleCode() {
        return AbnormalRuleEnum.RULE_3;
    }

    @Override
    public String getDescription() {
        return AbnormalRuleEnum.RULE_3.getDescription(CONSECUTIVE_COUNT);
    }

    @Override
    public List<Integer> detect(List<ChartPoint> points, BigDecimal cl, BigDecimal sigma) {
        List<Integer> abnormal = new ArrayList<>();
        if (points.size() < CONSECUTIVE_COUNT) {
            return abnormal;
        }
        for (int i = 0; i <= points.size() - CONSECUTIVE_COUNT; i++) {
            boolean increasing = true;
            boolean decreasing = true;
            for (int j = i; j < i + CONSECUTIVE_COUNT - 1; j++) {
                if (points.get(j).getValue().compareTo(points.get(j + 1).getValue()) >= 0) {
                    increasing = false;
                }
                if (points.get(j).getValue().compareTo(points.get(j + 1).getValue()) <= 0) {
                    decreasing = false;
                }
            }
            if (increasing || decreasing) {
                for (int j = i; j < i + CONSECUTIVE_COUNT; j++) {
                    if (!abnormal.contains(j)) {
                        abnormal.add(j);
                    }
                }
            }
        }
        return abnormal;
    }
}
