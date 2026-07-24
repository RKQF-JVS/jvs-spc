package cn.bctools.spc.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 产品 DTO
 */
@Data
@Schema(description = "产品")
public class ProductDto {

    @Schema(description = "主键")
    private String id;

    @Schema(description = "产品名称")
    private String name;

    @Schema(description = "描述")
    private String description;
}
