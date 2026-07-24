package cn.bctools.spc.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

/**
 * 总览看板 VO
 */
@Data
@Schema(description = "总览看板")
public class OverviewDashboardVo {

    @Schema(description = "产品总数")
    private long productCount;

    @Schema(description = "检测项目总数")
    private long itemCount;

    @Schema(description = "检测数据总数")
    private long dataCount;

    @Schema(description = "异常统计")
    private Map<String, Object> abnormalStats;

    @Schema(description = "各数据类型分布")
    private Map<String, Long> dataTypeDistribution;
}
