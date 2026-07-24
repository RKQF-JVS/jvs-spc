package cn.bctools.spc.rule.impl;

import cn.bctools.spc.enums.AbnormalRuleEnum;
import cn.bctools.spc.model.ChartResult.ChartPoint;
import cn.bctools.spc.rule.IAbnormalRule;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 规则7：连续15点都落在C区内（波动异常过小，±1西格玛）
 */
@Component
public class Rule7ZoneC implements IAbnormalRule {

    private static final int CONSECUTIVE_COUNT = 15;

    @Override
    public AbnormalRuleEnum getRuleCode() {
        return AbnormalRuleEnum.RULE_7;
    }

    @Override
    public String getDescription() {
        return AbnormalRuleEnum.RULE_7.getDescription(CONSECUTIVE_COUNT);
    }

    @Override
    public List<Integer> detect(List<ChartPoint> points, BigDecimal cl, BigDecimal sigma) {
        List<Integer> abnormal = new ArrayList<>();
        if (points.size() < CONSECUTIVE_COUNT) {
            return abnormal;
        }
        BigDecimal upperC = cl.add(sigma);  // +1σ
        BigDecimal lowerC = cl.subtract(sigma); // -1σ

        for (int i = 0; i <= points.size() - CONSECUTIVE_COUNT; i++) {
            boolean allInC = true;
            for (int j = i; j < i + CONSECUTIVE_COUNT; j++) {
                BigDecimal v = points.get(j).getValue();
                if (v.compareTo(upperC) > 0 || v.compareTo(lowerC) < 0) {
                    allInC = false;
                    break;
                }
            }
            if (allInC) {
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
