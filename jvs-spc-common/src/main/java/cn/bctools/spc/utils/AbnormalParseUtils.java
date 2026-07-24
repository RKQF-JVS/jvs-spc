package cn.bctools.spc.utils;

import cn.bctools.spc.enums.AbnormalRuleEnum;

import java.util.ArrayList;
import java.util.List;

public class AbnormalParseUtils {

    /**
     * 解析勾选的判异规则
     */
    public static List<AbnormalRuleEnum> parseRuleCodes(String abnormalRules) {
        List<AbnormalRuleEnum> codes = new ArrayList<>();
        if (abnormalRules == null || abnormalRules.trim().isEmpty()) {
            return codes;
        }
        for (String r : abnormalRules.split(",")) {
            String trimmed = r.trim();
            if (!trimmed.isEmpty()) {
                codes.add(AbnormalRuleEnum.valueOf(trimmed));
            }
        }
        return codes;
    }
}
