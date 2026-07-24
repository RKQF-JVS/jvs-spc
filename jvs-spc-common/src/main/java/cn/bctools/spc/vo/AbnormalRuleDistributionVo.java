package cn.bctools.spc.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 异常处理看板 - 触发规则分布VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "触发规则分布项")
public class AbnormalRuleDistributionVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "规则名称")
    private String name;

    @Schema(description = "触发次数")
    private Long value;
}
