package cn.bctools.spc.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 数据采集结果
 */
@Data
@Schema(description = "数据采集结果")
public class CollectResult {

    @Schema(description = "总数量")
    private int totalCount;

    @Schema(description = "成功数量")
    private int successCount;

    @Schema(description = "失败数量")
    private int failCount;

    @Schema(description = "失败明细")
    private List<FailDetail> failDetails = new ArrayList<>();

    /**
     * 失败明细
     */
    @Data
    @Schema(description = "导入失败明细")
    public static class FailDetail {
        private int rowIndex;
        private String reason;
    }

    /**
     * 添加失败记录
     */
    public void addFail(int rowIndex, String reason) {
        failCount++;
        failDetails.add(new FailDetail() {{
            setRowIndex(rowIndex);
            setReason(reason);
        }});
    }
}
