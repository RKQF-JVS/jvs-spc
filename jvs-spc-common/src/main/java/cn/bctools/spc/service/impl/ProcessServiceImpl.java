package cn.bctools.spc.service.impl;

import cn.bctools.spc.entity.Process;
import cn.bctools.spc.mapper.ProcessMapper;
import cn.bctools.spc.service.ProcessService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 工序服务实现
 */
@Service
public class ProcessServiceImpl extends ServiceImpl<ProcessMapper, Process> implements ProcessService {
}
