package cn.bctools.spc.collector;

import cn.bctools.spc.enums.CollectorType;
import cn.bctools.spc.model.CollectRequest;
import cn.bctools.spc.model.CollectResult;

/**
 * 数据采集器接口
 * <p>所有数据采集方式（Excel导入、实时流、API推送等）均实现此接口</p>
 * <p>新增数据源只需实现此接口并注册到 {@link DataCollectorRegistry}</p>
 */
public interface IDataCollector {

    /**
     * 数据源类型标识（唯一Key）
     *
     * @return 如 "EXCEL_IMPORT"、"MQTT_STREAM"
     */
    CollectorType getType();

    /**
     * 数据源类型描述
     */
    String getDescription();

    /**
     * 是否为实时采集
     */
    default boolean isRealtime() {
        return false;
    }

    /**
     * 批量采集（同步）
     *
     * @param request 采集请求
     * @return 采集结果
     */
    CollectResult collect(CollectRequest request);
}
