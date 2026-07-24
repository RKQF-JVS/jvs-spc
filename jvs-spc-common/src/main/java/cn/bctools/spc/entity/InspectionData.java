package cn.bctools.spc.entity;

import cn.bctools.database.entity.po.BasalPo;
import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 检测数据实体
 */
@Data
@Accessors(chain = true)
@TableName("spc_inspection_data")
public class InspectionData extends BasalPo implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    @Schema(description = "主键")
    private String id;

    @Schema(description = "检测项目ID")
    private String inspectionItemId;

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "检测时间")
    private LocalDateTime inspectTime;

    @Schema(description = "组号/序号")
    private Integer groupIndex;

    @Schema(description = "样本量")
    private Integer sampleCount;

    @Schema(description = "不良数/缺陷数（计数型）")
    private Integer defectCount;

    @Schema(description = "样本明细值JSON（计量型）")
    private String valuesJson;

    @Schema(description = "删除标识")
    @TableLogic
    private Boolean delFlag;

    @Schema(description = "租户ID")
    private String tenantId;
}
