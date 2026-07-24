package cn.bctools.spc.entity;

import cn.bctools.spc.enums.AbnormalLevelEnum;
import cn.bctools.spc.enums.AbnormalStatusEnum;
import cn.bctools.spc.model.AbnormalAffectScope;
import cn.bctools.spc.model.AbnormalRootCause;
import cn.bctools.spc.model.ViolatedRule;
import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.Fastjson2TypeHandler;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 异常记录实体
 */
@Data
@Accessors(chain = true)
@TableName(value = "spc_abnormal_record",autoResultMap = true)
public class AbnormalRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    @Schema(description = "主键")
    private String id;

    @Schema(description = "异常编号")
    private String code;

    @Schema(description = "检测项目ID")
    private String inspectionItemId;

    @Schema(description = "检测数据ID")
    private String inspectionDataId;

    @Schema(description = "异常时间")
    private LocalDateTime abnormalTime;

    @Schema(description = "异常等级")
    private AbnormalLevelEnum abnormalLevel;

    @Schema(description = "异常值")
    private BigDecimal abnormalValue;

    @Schema(description = "触发规则")
    @TableField(value = "abnormal_rules",typeHandler = Fastjson2TypeHandler.class)
    private List<ViolatedRule> abnormalRules;

    @Schema(description = "中心线CL")
    private BigDecimal cl;

    @Schema(description = "上控制限UCL")
    private BigDecimal ucl;

    @Schema(description = "下控制限LCL")
    private BigDecimal lcl;

    @Schema(description = "上规格限USL")
    private BigDecimal usl;

    @Schema(description = "下规格LSL")
    private BigDecimal lsl;

    @Schema(description = "状态")
    private AbnormalStatusEnum status;

    @Schema(description = "检测项负责人")
    private String owner;

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    @Schema(description = "修改时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

    @Schema(description = "删除标识")
    @TableLogic
    private Boolean delFlag;

    @Schema(description = "是否有效异常")
    private Boolean validAbnormal;

    @Schema(description = "确认时间")
    private LocalDateTime confirmTime;

    @Schema(description = "确认说明")
    private String confirmDesc;

    @Schema(description = "确认人 id")
    private String confirmUserId;

    @Schema(description = "确认人 名称")
    private String confirmUserName;

    @Schema(description = "处理人ID")
    private String handlerId;

    @Schema(description = "处理人名称")
    private String handlerName;

    @Schema(description = "计划完成时间")
    private LocalDateTime planFinishTime;

    @Schema(description = "是否已取用临时措施")
    private Boolean takenTempMeasure;

    @Schema(description = "临时措施")
    private String tempMeasure;

    @Schema(description = "根本原因")
    @TableField(value = "root_cause",typeHandler = Fastjson2TypeHandler.class)
    private AbnormalRootCause rootCause;

    @Schema(description = "是否影响生产")
    private Boolean affectProduction;

    @Schema(description = "影响范围")
    @TableField(value = "affect_scope",typeHandler = Fastjson2TypeHandler.class)
    private AbnormalAffectScope affectScope;

    @Schema(description = "租户ID")
    private String tenantId;
}
