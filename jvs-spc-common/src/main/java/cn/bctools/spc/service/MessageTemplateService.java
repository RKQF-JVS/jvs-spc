package cn.bctools.spc.service;

import cn.bctools.spc.entity.MessageTemplate;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface MessageTemplateService extends IService<MessageTemplate> {
    /**
     * 获取所有消息模板（简要列表）
     */
    List<MessageTemplate> listAll();
}
