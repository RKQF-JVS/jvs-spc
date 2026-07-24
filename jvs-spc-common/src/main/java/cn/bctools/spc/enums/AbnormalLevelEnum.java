package cn.bctools.spc.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum AbnormalLevelEnum {

    p1("p1"),
    p2("p2"),
    p3("p3"),
    p4("p4"),
    p5("p5"),
    ;

    @EnumValue
    private final String level;
}
