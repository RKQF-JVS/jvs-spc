package cn.bctools.spc.vo;

import cn.bctools.spc.enums.InspectionStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 树形目录 VO（产品-工序-检测项目）
 */
@Data
@Schema(description = "树形目录")
public class TreeVo {

    @Schema(description = "节点ID")
    private String id;

    @Schema(description = "父节点ID")
    private String parentId;

    @Schema(description = "节点名称")
    private String name;

    @Schema(description = "节点类型：PRODUCT/PROCESS/ITEM")
    private String type;

    @Schema(description = "运行状态：NORMAL正常/WARNING预警/ABNORMAL异常（仅检测项有值）")
    private InspectionStatusEnum runtimeStatus;

    @Schema(description = "排序号")
    private Integer sort;

    @Schema(description = "子节点")
    private List<TreeVo> children = new ArrayList<>();
}
