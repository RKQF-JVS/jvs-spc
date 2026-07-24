package cn.bctools.spc.entity;

import cn.bctools.database.entity.po.BasalPo;
import cn.bctools.permission.dto.AuthRole;
import cn.bctools.permission.enums.OperationType;
import cn.bctools.permission.handler.ListAuthRoleTypeHandler;
import cn.bctools.spc.enums.DataTypeEnum;
import cn.bctools.spc.enums.InspectionStatusEnum;
import cn.bctools.spc.enums.OverflowStrategyEnum;
import cn.bctools.spc.enums.SamplingMethodEnum;
import cn.bctools.spc.vo.ControlLimitSnapshot;
import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 检测项目实体（SPC 分析的核心配置单元）
 */
@Data
@Accessors(chain = true)
@TableName(value = "spc_inspection_item",autoResultMap = true)
public class InspectionItem extends BasalPo implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_UUID)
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

    @Schema(description = "抽样配置（如每小时5件）")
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

    @Schema(description = "启用的判异规则，逗号分隔")
    private String abnormalRules;

    @Schema(description = "责任人")
    private String owner;

    @Schema(description = "权限类型：false=公开，true=自定义")
    @TableField(updateStrategy = FieldStrategy.NEVER)
    private Boolean roleType;

    @Schema(description = "权限组配置（JSON）")
    @TableField(typeHandler = ListAuthRoleTypeHandler.class,updateStrategy = FieldStrategy.NEVER)
    private List<AuthRole> role;

    @Schema(description = "消息通知配置（JSON）")
    @TableField(typeHandler = JacksonTypeHandler.class, updateStrategy = FieldStrategy.NEVER)
    private List<MessageNotifyConfig> messageNotifyConfigs;

    @Schema(description = "控制限快照（JSON，导入数据时自动计算）")
    @TableField(typeHandler = JacksonTypeHandler.class, updateStrategy = FieldStrategy.NEVER)
    private List<ControlLimitSnapshot> controlLimits;

    @Schema(description = "检测项状态")
    private InspectionStatusEnum runtimeStatus;

    @Schema(description = "是否固定控制限")
    @TableField(updateStrategy = FieldStrategy.NEVER)
    private Boolean fixedLimitIs;

    @TableField(exist = false)
    @Schema(description = "当前用户可执行的操作列表")
    private List<OperationType> operationList;

    @Schema(description = "删除标识")
    @TableLogic
    private Boolean delFlag;

    @Schema(description = "租户ID")
    private String tenantId;
}
