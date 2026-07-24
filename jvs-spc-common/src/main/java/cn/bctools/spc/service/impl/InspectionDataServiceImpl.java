package cn.bctools.spc.service.impl;

import cn.bctools.spc.entity.InspectionData;
import cn.bctools.spc.mapper.InspectionDataMapper;
import cn.bctools.spc.service.InspectionDataService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 检测数据服务实现
 */
@Service
public class InspectionDataServiceImpl extends ServiceImpl<InspectionDataMapper, InspectionData> implements InspectionDataService {
}
