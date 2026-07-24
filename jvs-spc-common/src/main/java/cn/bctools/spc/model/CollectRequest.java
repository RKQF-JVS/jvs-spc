package cn.bctools.spc.model;

import cn.bctools.spc.enums.CollectorType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 数据采集请求
 */
@Data
@Schema(description = "数据采集请求")
public class CollectRequest {

    @Schema(description = "检测项目ID")
    private String inspectionItemId;

    @Schema(description = "数据源类型")
    private CollectorType sourceType;

    @Schema(description = "原始数据（文件流/JSON等）")
    private Object rawData;

    @Schema(description = "文件路径（Excel导入时使用）")
    private String filePath;
}
