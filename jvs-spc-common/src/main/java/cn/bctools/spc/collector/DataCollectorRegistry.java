package cn.bctools.spc.collector;

import cn.bctools.spc.enums.CollectorType;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 数据采集器注册中心
 * <p>Spring 启动时自动扫描所有 {@link IDataCollector} 实现类并注册</p>
 */
@Slf4j
@Component
public class DataCollectorRegistry {

    private final Map<CollectorType, IDataCollector> collectors = new ConcurrentHashMap<>();
    private final Map<CollectorType, IRealtimeDataCollector> realtimeCollectors = new ConcurrentHashMap<>();

    @Autowired
    private List<IDataCollector> collectorList;

    @PostConstruct
    public void init() {
        for (IDataCollector collector : collectorList) {
            collectors.put(collector.getType(), collector);
            if (collector instanceof IRealtimeDataCollector) {
                realtimeCollectors.put(collector.getType(), (IRealtimeDataCollector) collector);
            }
            log.info("注册数据采集器: {} - {}", collector.getType(), collector.getDescription());
        }
    }

    /**
     * 按类型获取采集器
     */
    public IDataCollector get(CollectorType type) {
        return collectors.get(type);
    }

    /**
     * 获取实时采集器
     */
    public IRealtimeDataCollector getRealtime(CollectorType type) {
        return realtimeCollectors.get(type);
    }

    /**
     * 获取所有已注册的采集器
     */
    public List<IDataCollector> listAll() {
        return new ArrayList<>(collectors.values());
    }

    /**
     * 动态注册采集器
     */
    public void register(IDataCollector collector) {
        collectors.put(collector.getType(), collector);
    }
}
