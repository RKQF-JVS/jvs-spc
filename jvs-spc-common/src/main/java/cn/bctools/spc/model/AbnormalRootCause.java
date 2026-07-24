package cn.bctools.spc.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@Accessors(chain = true)
public class AbnormalRootCause implements Serializable {

    @Schema(description = "根本原因")
    private String rootCause;

    @Schema(description = "根本原因分析")
    private String analysis;

}
