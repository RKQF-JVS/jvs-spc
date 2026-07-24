package cn.bctools.spc.service.impl;

import cn.bctools.spc.entity.DataImportHistory;
import cn.bctools.spc.mapper.DataImportHistoryMapper;
import cn.bctools.spc.service.DataImportHistoryService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 数据导入历史服务实现
 */
@Service
public class DataImportHistoryServiceImpl extends ServiceImpl<DataImportHistoryMapper, DataImportHistory>
        implements DataImportHistoryService {

    @Override
    public List<DataImportHistory> listByInspectionItemId(String inspectionItemId) {
        return list(Wrappers.<DataImportHistory>lambdaQuery()
                .eq(DataImportHistory::getInspectionItemId, inspectionItemId)
                .orderByDesc(DataImportHistory::getCreateTime));
    }
}
