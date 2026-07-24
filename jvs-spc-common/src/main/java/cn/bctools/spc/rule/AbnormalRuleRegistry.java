package cn.bctools.spc.rule;

import cn.bctools.spc.enums.AbnormalRuleEnum;
import cn.bctools.spc.model.ChartResult.ChartPoint;
import cn.bctools.spc.model.ViolatedRule;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 判异规则注册中心
 * <p>Spring 启动时自动扫描所有 {@link IAbnormalRule} 并注册</p>
 */
@Slf4j
@Component
public class AbnormalRuleRegistry {

    private final Map<AbnormalRuleEnum, IAbnormalRule> rules = new ConcurrentHashMap<>();

    @Autowired
    private List<IAbnormalRule> ruleList;

    @PostConstruct
    public void init() {
        for (IAbnormalRule rule : ruleList) {
            rules.put(rule.getRuleCode(), rule);
            log.info("注册判异规则: {} - {}", rule.getRuleCode(), rule.getDescription());
        }
    }

    /**
     * 按检测项目勾选的规则，批量执行判异
     *
     * @param points   数据点序列
     * @param ruleCodes 启用的规则编号列表
     * @param cl       中心线
     * @param sigma    标准差
     */
    public void execute(List<ChartPoint> points, List<AbnormalRuleEnum> ruleCodes, BigDecimal cl, BigDecimal sigma) {
        for (AbnormalRuleEnum code : ruleCodes) {
            IAbnormalRule rule = rules.get(code);
            if (rule == null) {
                continue;
            }
            List<Integer> abnormalIndices = rule.detect(points, cl, sigma);
            for (Integer idx : abnormalIndices) {
                if (idx >= 0 && idx < points.size()) {
                    ChartPoint point = points.get(idx);
                    point.setAbnormal(true);
                    List<ViolatedRule> violated = point.getViolatedRules();
                    if (violated == null) {
                        violated = new ArrayList<>();
                        point.setViolatedRules(violated);
                    }
                    violated.add(new ViolatedRule(rule.getRuleCode(), rule.getDescription()));
                }
            }
        }
    }

    /**
     * 获取所有已注册的规则
     */
    public List<IAbnormalRule> listAll() {
        return new java.util.ArrayList<>(rules.values());
    }
}
