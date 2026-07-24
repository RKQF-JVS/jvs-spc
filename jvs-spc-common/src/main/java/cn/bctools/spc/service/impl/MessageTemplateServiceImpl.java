package cn.bctools.spc.service.impl;

import cn.bctools.spc.entity.MessageTemplate;
import cn.bctools.spc.service.MessageTemplateService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.bctools.spc.mapper.MessageTemplateMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageTemplateServiceImpl extends ServiceImpl<MessageTemplateMapper, MessageTemplate> implements MessageTemplateService {

    @Override
    public List<MessageTemplate> listAll() {
        return this.lambdaQuery()
                .select(MessageTemplate::getId, MessageTemplate::getName, MessageTemplate::getMessageType, MessageTemplate::getTitle)
                .orderByDesc(MessageTemplate::getCreateTime)
                .list();
    }
}
