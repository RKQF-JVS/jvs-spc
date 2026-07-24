package cn.bctools.spc.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 异常处理看板 - 趋势数据VO
 */
@Data
@Schema(description = "异常处理看板趋势数据")
public class AbnormalTrendVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "日期列表")
    private List<String> dates;

    @Schema(description = "每日新增数")
    private List<Long> newCount;

    @Schema(description = "每日关闭数")
    private List<Long> closedCount;

    public AbnormalTrendVo(List<String> dates, List<Long> newCount, List<Long> closedCount) {
        this.dates = dates;
        this.newCount = newCount;
        this.closedCount = closedCount;
    }

    public AbnormalTrendVo() {
    }
}
