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
import java.time.LocalDateTime;

/**
 * 数据导入历史实体
 */
@Data
@Accessors(chain = true)
@TableName("spc_data_import_history")
public class DataImportHistory extends BasalPo implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    @Schema(description = "主键")
    private String id;

    @Schema(description = "检测项目ID")
    private String inspectionItemId;

    @Schema(description = "原始文件名")
    private String fileName;

    @Schema(description = "OSS存储路径")
    private String filePath;

    @Schema(description = "文件大小（字节）")
    private Long fileSize;

    @Schema(description = "导入总行数")
    private Integer totalCount;

    @Schema(description = "成功行数")
    private Integer successCount;

    @Schema(description = "失败行数")
    private Integer failCount;

    @Schema(description = "采集时间（数据对应的检测时间）")
    private LocalDateTime collectTime;

    @Schema(description = "导入状态：SUCCESS/FAIL/PARTIAL")
    private String status;

    @Schema(description = "删除标识")
    @TableLogic
    private Boolean delFlag;

    @Schema(description = "租户ID")
    private String tenantId;
}
