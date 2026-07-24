package cn.bctools.spc.collector;

/**
 * 实时数据采集器接口
 * <p>继承 {@link IDataCollector}，扩展异步推送能力</p>
 * <p>后续 MQTT/OPC UA/WebSocket 等实时数据源实现此接口</p>
 */
public interface IRealtimeDataCollector extends IDataCollector {

    /**
     * 启动实时监听
     *
     * @param inspectionItemId 检测项目ID
     * @param configJson      连接配置JSON
     * @param listener        数据回调
     */
    void start(String inspectionItemId, String configJson, RealtimeDataListener listener);

    /**
     * 停止实时监听
     */
    void stop();

    /**
     * 数据到达时的回调接口
     */
    interface RealtimeDataListener {
        /**
         * 单条实时数据到达
         *
         * @param inspectionItemId 检测项目ID
         * @param rawValue        原始值
         * @param timestamp       时间戳
         */
        void onData(String inspectionItemId, Object rawValue, long timestamp);
    }
}
