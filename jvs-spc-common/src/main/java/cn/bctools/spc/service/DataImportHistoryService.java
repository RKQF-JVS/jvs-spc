package cn.bctools.spc.service;

import cn.bctools.spc.entity.DataImportHistory;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 数据导入历史服务
 */
public interface DataImportHistoryService extends IService<DataImportHistory> {

    /**
     * 根据检测项ID查询导入历史
     *
     * @param inspectionItemId 检测项目ID
     * @return 导入历史列表（按时间倒序）
     */
    List<DataImportHistory> listByInspectionItemId(String inspectionItemId);
}
