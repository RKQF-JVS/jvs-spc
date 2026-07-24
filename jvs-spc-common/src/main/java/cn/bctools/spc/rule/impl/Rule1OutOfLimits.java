package cn.bctools.spc.rule.impl;

import cn.bctools.spc.enums.AbnormalRuleEnum;
import cn.bctools.spc.model.ChartResult.ChartPoint;
import cn.bctools.spc.rule.IAbnormalRule;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 规则1：1个点超出UCL/LCL（明显失控）
 */
@Component
public class Rule1OutOfLimits implements IAbnormalRule {

    @Override
    public AbnormalRuleEnum getRuleCode() {
        return AbnormalRuleEnum.RULE_1;
    }

    @Override
    public String getDescription() {
        return AbnormalRuleEnum.RULE_1.getDescription();
    }

    @Override
    public List<Integer> detect(List<ChartPoint> points, BigDecimal cl, BigDecimal sigma) {
        List<Integer> abnormal = new ArrayList<>();
        BigDecimal ucl = cl.add(sigma.multiply(BigDecimal.valueOf(3)));
        BigDecimal lcl = cl.subtract(sigma.multiply(BigDecimal.valueOf(3)));
        for (ChartPoint p : points) {
            if (p.getValue().compareTo(ucl) > 0 || p.getValue().compareTo(lcl) < 0) {
                abnormal.add(points.indexOf(p));
            }
        }
        return abnormal;
    }
}
