package cn.bctools.spc.service;

import cn.bctools.spc.entity.MessageNotifyConfig;

import java.util.List;
import java.util.Map;

public interface MessageNotifyService {

    /**
     * 发送异常通知
     *
     * @param inspectionItemId 检测项ID
     * @param params           模板参数
     */
    void notifyAbnormal(String inspectionItemId, Map<String, Object> params);

    /**
     * 发送控制限固化通知
     *
     * @param inspectionItemId 检测项ID
     * @param params           模板参数
     */
    void notifyFixed(String inspectionItemId, Map<String, Object> params);

    /**
     * 获取检测项的消息通知配置
     */
    List<MessageNotifyConfig> getConfigs(String inspectionItemId);
}
