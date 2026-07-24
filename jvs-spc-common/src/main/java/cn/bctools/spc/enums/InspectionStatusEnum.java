package cn.bctools.spc.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 检测项目启用状态
 */
@Getter
@AllArgsConstructor
@Schema(description = "检测项目状态")
public enum InspectionStatusEnum {

    NORMAL("NORMAL", "正常"),
    WARNING("WARNING", "警告"),
    ABNORMAL("ABNORMAL", "异常"),
    ;

    @EnumValue
    private final String code;
    private final String description;
}
