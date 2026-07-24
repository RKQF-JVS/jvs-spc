package cn.bctools.spc.rule;

import cn.bctools.spc.enums.AbnormalRuleEnum;
import cn.bctools.spc.model.ChartResult.ChartPoint;

import java.math.BigDecimal;
import java.util.List;

/**
 * 判异规则接口
 * <p>当前 8 条判异规则及后续扩展均实现此接口</p>
 */
public interface IAbnormalRule {

    /**
     * 规则编号
     */
    AbnormalRuleEnum getRuleCode();

    /**
     * 规则描述
     */
    String getDescription();

    /**
     * 执行判异
     *
     * @param points 数据点序列
     * @param cl     中心线
     * @param sigma  标准差（用于区域划分）
     * @return 触发异常的数据点序号列表
     */
    List<Integer> detect(List<ChartPoint> points, BigDecimal cl, BigDecimal sigma);
}
