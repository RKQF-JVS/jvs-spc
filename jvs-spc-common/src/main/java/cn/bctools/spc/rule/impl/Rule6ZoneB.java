package cn.bctools.spc.rule.impl;

import cn.bctools.spc.enums.AbnormalRuleEnum;
import cn.bctools.spc.model.ChartResult.ChartPoint;
import cn.bctools.spc.rule.IAbnormalRule;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 规则6：连续5点中有4点落在同侧B区或更外侧（过程偏移明显，±2西格玛）
 */
@Component
public class Rule6ZoneB implements IAbnormalRule {

    @Override
    public AbnormalRuleEnum getRuleCode() {
        return AbnormalRuleEnum.RULE_6;
    }

    @Override
    public String getDescription() {
        return AbnormalRuleEnum.RULE_6.getDescription();
    }

    @Override
    public List<Integer> detect(List<ChartPoint> points, BigDecimal cl, BigDecimal sigma) {
        List<Integer> abnormal = new ArrayList<>();
        if (points.size() < 5) {
            return abnormal;
        }
        BigDecimal upperB = cl.add(sigma);  // +1σ
        BigDecimal lowerB = cl.subtract(sigma); // -1σ

        for (int i = 0; i <= points.size() - 5; i++) {
            int aboveCount = 0;
            int belowCount = 0;
            List<Integer> aboveIdx = new ArrayList<>();
            List<Integer> belowIdx = new ArrayList<>();
            for (int j = i; j < i + 5; j++) {
                if (points.get(j).getValue().compareTo(upperB) >= 0) {
                    aboveCount++;
                    aboveIdx.add(j);
                }
                if (points.get(j).getValue().compareTo(lowerB) <= 0) {
                    belowCount++;
                    belowIdx.add(j);
                }
            }
            if (aboveCount >= 4) {
                for (int idx : aboveIdx) {
                    if (!abnormal.contains(idx)) abnormal.add(idx);
                }
            }
            if (belowCount >= 4) {
                for (int idx : belowIdx) {
                    if (!abnormal.contains(idx)) abnormal.add(idx);
                }
            }
        }
        return abnormal;
    }
}
