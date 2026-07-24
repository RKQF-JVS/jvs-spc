package cn.bctools.spc.chart;

import cn.bctools.spc.enums.DataTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 控制图注册中心
 * <p>Spring 启动时自动扫描所有 {@link IControlChartCalculator} 并按数据类型注册</p>
 * <p>一个数据类型只对应一个计算器</p>
 */
@Slf4j
@Component
public class ControlChartRegistry {

    private final Map<DataTypeEnum, IControlChartCalculator> calculators = new ConcurrentHashMap<>();

    @Autowired
    private List<IControlChartCalculator> calculatorList;

    @PostConstruct
    public void init() {
        for (IControlChartCalculator calculator : calculatorList) {
            DataTypeEnum dataType = calculator.getSupportedDataType();
            IControlChartCalculator existing = calculators.put(dataType, calculator);
            if (existing != null) {
                log.warn("数据类型[{}]存在多个计算器实现，后者覆盖前者: {} -> {}",
                        dataType, existing.getClass().getSimpleName(), calculator.getClass().getSimpleName());
            }
            log.info("注册控制图计算器: {} - 数据类型[{}] - {}", calculator.getClass().getSimpleName(),
                    dataType, calculator.getChartName());
        }
    }

    /**
     * 按数据类型获取计算器
     */
    public IControlChartCalculator get(DataTypeEnum dataType) {
        IControlChartCalculator calculator = calculators.get(dataType);
        if (calculator == null) {
            throw new IllegalArgumentException("不支持的数据类型: " + dataType);
        }
        return calculator;
    }

    /**
     * 获取所有已注册的计算器
     */
    public List<IControlChartCalculator> listAll() {
        return List.copyOf(calculators.values());
    }

    /**
     * 动态注册
     */
    public void register(IControlChartCalculator calculator) {
        calculators.put(calculator.getSupportedDataType(), calculator);
    }
}
