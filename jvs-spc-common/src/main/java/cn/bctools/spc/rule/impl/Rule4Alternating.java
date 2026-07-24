package cn.bctools.spc.rule.impl;

import cn.bctools.spc.enums.AbnormalRuleEnum;
import cn.bctools.spc.model.ChartResult.ChartPoint;
import cn.bctools.spc.rule.IAbnormalRule;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 规则4：连续14点上下交替（可能有人为调整或周期波动）
 */
@Component
public class Rule4Alternating implements IAbnormalRule {

    private static final int CONSECUTIVE_COUNT = 14;

    @Override
    public AbnormalRuleEnum getRuleCode() {
        return AbnormalRuleEnum.RULE_4;
    }

    @Override
    public String getDescription() {
        return AbnormalRuleEnum.RULE_4.getDescription(CONSECUTIVE_COUNT);
    }

    @Override
    public List<Integer> detect(List<ChartPoint> points, BigDecimal cl, BigDecimal sigma) {
        List<Integer> abnormal = new ArrayList<>();
        if (points.size() < CONSECUTIVE_COUNT) {
            return abnormal;
        }
        for (int i = 0; i <= points.size() - CONSECUTIVE_COUNT; i++) {
            boolean alternating = true;
            for (int j = i; j < i + CONSECUTIVE_COUNT - 1; j++) {
                BigDecimal curr = points.get(j).getValue();
                BigDecimal next = points.get(j + 1).getValue();
                // 相邻点必须在CL两侧交替
                boolean currAbove = curr.compareTo(cl) > 0;
                boolean nextAbove = next.compareTo(cl) > 0;
                if (currAbove == nextAbove) {
                    alternating = false;
                    break;
                }
            }
            if (alternating) {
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
