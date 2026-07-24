package cn.bctools.spc.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 工序 DTO
 */
@Data
@Schema(description = "工序")
public class ProcessDto {

    @Schema(description = "主键")
    private String id;

    @Schema(description = "产品ID")
    private String productId;

    @Schema(description = "工序名称")
    private String name;

    @Schema(description = "描述")
    private String description;
}
