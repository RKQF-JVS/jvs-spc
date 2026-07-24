package cn.bctools.spc.enums;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 数据超出时的舍弃策略
 */
@Getter
@AllArgsConstructor
@Schema(description = "超出数据舍弃策略")
public enum OverflowStrategyEnum {

    HEAD("HEAD", "取头部，舍弃尾部"),
    TAIL("TAIL", "取尾部，舍弃头部");

    private final String code;
    private final String description;
}
