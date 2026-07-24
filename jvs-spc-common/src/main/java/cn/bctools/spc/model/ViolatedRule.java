package cn.bctools.spc.model;

import cn.bctools.spc.enums.AbnormalRuleEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;

@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class ViolatedRule implements Serializable {
    @Serial
    private static final long serialVersionUID = 891549799615814406L;

    @Schema(description = "规则编号")
    private AbnormalRuleEnum ruleCode;
    @Schema(description = "规则描述")
    private String ruleDescription;

}