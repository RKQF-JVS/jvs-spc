package cn.bctools.spc.service.impl;

import cn.bctools.spc.entity.DataSource;
import cn.bctools.spc.mapper.DataSourceMapper;
import cn.bctools.spc.service.DataSourceService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 数据源配置服务实现
 */
@Service
public class DataSourceServiceImpl extends ServiceImpl<DataSourceMapper, DataSource> implements DataSourceService {
}
