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

/**
 * 工序实体
 */
@Data
@Accessors(chain = true)
@TableName("spc_process")
public class Process extends BasalPo implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    @Schema(description = "主键")
    private String id;

    @Schema(description = "产品ID")
    private String productId;

    @Schema(description = "工序名称")
    private String name;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "删除标识")
    @TableLogic
    private Boolean delFlag;

    @Schema(description = "租户ID")
    private String tenantId;
}
