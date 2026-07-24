package cn.bctools.spc.service.impl;

import cn.bctools.spc.entity.AbnormalHandle;
import cn.bctools.spc.mapper.AbnormalHandleMapper;
import cn.bctools.spc.service.AbnormalHandleService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 异常处理记录服务实现
 */
@Service
public class AbnormalHandleServiceImpl extends ServiceImpl<AbnormalHandleMapper, AbnormalHandle> implements AbnormalHandleService {
}
