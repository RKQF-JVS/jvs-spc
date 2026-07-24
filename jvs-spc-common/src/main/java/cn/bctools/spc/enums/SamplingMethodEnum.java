package cn.bctools.spc.enums;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 抽样方式枚举
 */
@Getter
@AllArgsConstructor
@Schema(description = "抽样方式")
public enum SamplingMethodEnum {

    BY_TIME("BY_TIME", "按时间"),
    BY_BATCH("BY_BATCH", "按批次"),
    BY_SEQUENCE("BY_SEQUENCE", "按导入顺序"),
    BY_OUTPUT("BY_OUTPUT", "按产量（暂定）");

    private final String code;
    private final String description;
}
