package cn.bctools.spc.enums;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * SPC 数据类型枚举
 */
@Getter
@AllArgsConstructor
@Schema(description = "数据类型")
public enum DataTypeEnum {

    VARIABLE_GROUPED("VARIABLE_GROUPED", "分组计量型"),
    VARIABLE_SINGLE("VARIABLE_SINGLE", "单值计量型"),
    ATTRIBUTE_P("ATTRIBUTE_P", "不良率型"),
    ATTRIBUTE_C("ATTRIBUTE_C", "缺陷数型");

    private final String code;
    private final String description;
}
