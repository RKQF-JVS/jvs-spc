package cn.bctools.spc.rule.impl;

import cn.bctools.spc.enums.AbnormalRuleEnum;
import cn.bctools.spc.model.ChartResult.ChartPoint;
import cn.bctools.spc.rule.IAbnormalRule;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 规则8：连续8点都落在C区外，且分布在两侧（波动异常变大或数据混杂）
 */
@Component
public class Rule8OutsideC implements IAbnormalRule {

    private static final int CONSECUTIVE_COUNT = 8;

    @Override
    public AbnormalRuleEnum getRuleCode() {
        return AbnormalRuleEnum.RULE_8;
    }

    @Override
    public String getDescription() {
        return AbnormalRuleEnum.RULE_8.getDescription(CONSECUTIVE_COUNT);
    }
    @Override
    public List<Integer> detect(List<ChartPoint> points, BigDecimal cl, BigDecimal sigma) {
        List<Integer> abnormal = new ArrayList<>();
        if (points.size() < CONSECUTIVE_COUNT) {
            return abnormal;
        }
        BigDecimal upperC = cl.add(sigma);
        BigDecimal lowerC = cl.subtract(sigma);

        for (int i = 0; i <= points.size() - CONSECUTIVE_COUNT; i++) {
            boolean allOutsideC = true;
            boolean hasAbove = false;
            boolean hasBelow = false;
            for (int j = i; j < i + CONSECUTIVE_COUNT; j++) {
                BigDecimal v = points.get(j).getValue();
                if (v.compareTo(upperC) <= 0 && v.compareTo(lowerC) >= 0) {
                    // 在C区内
                    allOutsideC = false;
                    break;
                }
                if (v.compareTo(cl) > 0) {
                    hasAbove = true;
                } else {
                    hasBelow = true;
                }
            }
            if (allOutsideC && hasAbove && hasBelow) {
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
