package cn.bctools.spc.rule.impl;

import cn.bctools.spc.enums.AbnormalRuleEnum;
import cn.bctools.spc.model.ChartResult.ChartPoint;
import cn.bctools.spc.rule.IAbnormalRule;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 规则5：连续3点中有2点落在同侧A区或更外侧（接近控制限，风险升高，±3西格玛）
 */
@Component
public class Rule5ZoneA implements IAbnormalRule {

    @Override
    public AbnormalRuleEnum getRuleCode() {
        return AbnormalRuleEnum.RULE_5;
    }

    @Override
    public String getDescription() {
        return AbnormalRuleEnum.RULE_5.getDescription();
    }
    @Override
    public List<Integer> detect(List<ChartPoint> points, BigDecimal cl, BigDecimal sigma) {
        List<Integer> abnormal = new ArrayList<>();
        if (points.size() < 3) {
            return abnormal;
        }
        BigDecimal upperA = cl.add(sigma.multiply(BigDecimal.valueOf(2)));  // +2σ
        BigDecimal lowerA = cl.subtract(sigma.multiply(BigDecimal.valueOf(2))); // -2σ

        for (int i = 0; i <= points.size() - 3; i++) {
            int aboveCount = 0;
            int belowCount = 0;
            List<Integer> aboveIdx = new ArrayList<>();
            List<Integer> belowIdx = new ArrayList<>();
            for (int j = i; j < i + 3; j++) {
                if (points.get(j).getValue().compareTo(upperA) >= 0) {
                    aboveCount++;
                    aboveIdx.add(j);
                }
                if (points.get(j).getValue().compareTo(lowerA) <= 0) {
                    belowCount++;
                    belowIdx.add(j);
                }
            }
            if (aboveCount >= 2) {
                for (int idx : aboveIdx) {
                    if (!abnormal.contains(idx)) abnormal.add(idx);
                }
            }
            if (belowCount >= 2) {
                for (int idx : belowIdx) {
                    if (!abnormal.contains(idx)) abnormal.add(idx);
                }
            }
        }
        return abnormal;
    }
}
