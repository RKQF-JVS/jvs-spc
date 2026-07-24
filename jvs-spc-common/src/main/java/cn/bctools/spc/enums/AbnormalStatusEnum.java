package cn.bctools.spc.enums;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 异常工单状态
 */
@Getter
@AllArgsConstructor
@Schema(description = "异常状态")
public enum AbnormalStatusEnum {

    PENDING("PENDING", "待确认"),
    ANALYSIS("ANALYSIS", "定位中"),
    PROCESSING("PROCESSING", "处理中"),
    CLOSED("CLOSED", "已关闭");

    private final String code;
    private final String description;
}
