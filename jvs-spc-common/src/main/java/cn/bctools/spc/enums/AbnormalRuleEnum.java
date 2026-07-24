package cn.bctools.spc.enums;

import cn.hutool.core.util.StrUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum AbnormalRuleEnum {

    RULE_1("RULE_1","1个点超出UCL/LCL",null),
    RULE_2("RULE_2","连续{}个点在CL同一侧",9),
    RULE_3("RULE_3","连续{}个点递增或递减",6),
    RULE_4("RULE_4", "连续{}个点上下交替",14),
    RULE_5("RULE_5", "连续3点中有2点落在同侧A区或更外侧",null),
    RULE_6("RULE_6", "连续5点中有4点落在同侧B区或更外侧",null),
    RULE_7("RULE_7", "连续{}个点都落在C区内",15),
    RULE_8("RULE_8", "连续{}个点都落在C区外且分布在两侧",8),
    ;

    private final String code;
    private final String decFormat;
    private final Integer defaultCount;


    public String getDescription() {
        return getDescription(null);
    }

    public String getDescription(Integer count) {
        if (defaultCount != null) {
            if (count == null) {
                count = defaultCount;
            }
            return StrUtil.format(decFormat, count);
        }
        return this.getDecFormat();
    }

}
