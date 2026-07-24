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
 * 数据源配置实体
 */
@Data
@Accessors(chain = true)
@TableName("spc_data_source")
public class DataSource extends BasalPo implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    @Schema(description = "主键")
    private String id;

    @Schema(description = "检测项目ID")
    private String inspectionItemId;

    @Schema(description = "数据源类型：EXCEL_IMPORT/MQTT_STREAM/OPC_UA等")
    private String sourceType;

    @Schema(description = "数据源配置JSON")
    private String configJson;

    @Schema(description = "状态：1启用 0停用")
    private Integer status;

    @Schema(description = "删除标识")
    @TableLogic
    private Boolean delFlag;
}
