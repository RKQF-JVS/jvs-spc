package cn.bctools.spc.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 异常处理看板 - 指标卡片VO
 */
@Data
@Schema(description = "异常处理看板指标卡片")
public class AbnormalDashboardStatsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "待处理总数（待确认+定位中）")
    private Long pending;

    @Schema(description = "今日新增待处理数")
    private Long pendingToday;

    @Schema(description = "处理中数")
    private Long processing;

    @Schema(description = "今日已关闭数")
    private Long closedToday;

    @Schema(description = "处理率(%)")
    private Double closeRate;
}
