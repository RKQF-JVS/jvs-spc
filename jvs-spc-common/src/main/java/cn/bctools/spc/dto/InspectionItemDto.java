package cn.bctools.spc.dto;

import cn.bctools.spc.enums.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 检测项目 DTO
 */
@Data
@Schema(description = "检测项目")
public class InspectionItemDto {

    @Schema(description = "主键")
    private String id;

    @Schema(description = "工序ID")
    private String processId;

    @Schema(description = "项目名称")
    private String name;

    @Schema(description = "检测单位")
    private String unit;

    @Schema(description = "数据类型")
    private DataTypeEnum dataType;

    @Schema(description = "抽样方式")
    private SamplingMethodEnum samplingMethod;

    @Schema(description = "抽样配置")
    private String samplingConfig;

    @Schema(description = "超出数据舍弃策略")
    private OverflowStrategyEnum overflowStrategy;

    @Schema(description = "规格上限")
    private BigDecimal usl;

    @Schema(description = "规格下限")
    private BigDecimal lsl;

    @Schema(description = "目标值")
    private BigDecimal targetValue;

    @Schema(description = "CPK目标值")
    private BigDecimal cpkTarget;

    @Schema(description = "启用的判异规则")
    private String abnormalRules;

    @Schema(description = "责任人")
    private String owner;
}
