package cn.bctools.spc.entity;

import cn.bctools.database.entity.po.BasalPo;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 固化控制限实体
 * <p>用户可基于当前数据计算出的控制限进行固化，固化后即使上传新数据，控制限也不再变动</p>
 */
@Data
@Accessors(chain = true)
@TableName("spc_fixed_control_limit")
public class FixedControlLimit extends BasalPo implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    @Schema(description = "主键")
    private String id;

    @Schema(description = "检测项目ID")
    private String inspectionItemId;

    @Schema(description = "子图名称（如 Xbar图、R图、S图）")
    private String subChartName;

    @Schema(description = "中心线")
    private BigDecimal cl;

    @Schema(description = "上控制限")
    private BigDecimal ucl;

    @Schema(description = "下控制限")
    private BigDecimal lcl;

    @Schema(description = "删除标识")
    @TableLogic
    private Boolean delFlag;

    @Schema(description = "租户ID")
    private String tenantId;
}
