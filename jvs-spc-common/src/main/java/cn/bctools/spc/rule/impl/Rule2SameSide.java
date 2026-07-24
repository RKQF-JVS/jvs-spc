package cn.bctools.spc.rule.impl;

import cn.bctools.spc.enums.AbnormalRuleEnum;
import cn.bctools.spc.model.ChartResult.ChartPoint;
import cn.bctools.spc.rule.IAbnormalRule;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 规则2：连续9点在CL同一侧（过程中心偏移）
 */
@Component
public class Rule2SameSide implements IAbnormalRule {

    private static final int CONSECUTIVE_COUNT = 9;

    @Override
    public AbnormalRuleEnum getRuleCode() {
        return AbnormalRuleEnum.RULE_2;
    }

    @Override
    public String getDescription() {
        return AbnormalRuleEnum.RULE_2.getDescription(CONSECUTIVE_COUNT);
    }

    @Override
    public List<Integer> detect(List<ChartPoint> points, BigDecimal cl, BigDecimal sigma) {
        List<Integer> abnormal = new ArrayList<>();
        if (points.size() < CONSECUTIVE_COUNT) {
            return abnormal;
        }
        for (int i = 0; i <= points.size() - CONSECUTIVE_COUNT; i++) {
            boolean allAbove = true;
            boolean allBelow = true;
            for (int j = i; j < i + CONSECUTIVE_COUNT; j++) {
                if (points.get(j).getValue().compareTo(cl) >= 0) {
                    allBelow = false;
                }
                if (points.get(j).getValue().compareTo(cl) <= 0) {
                    allAbove = false;
                }
            }
            if (allAbove || allBelow) {
                // 标记连续段中的所有点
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
