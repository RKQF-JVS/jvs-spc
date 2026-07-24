package cn.bctools.spc.service;

import cn.bctools.spc.model.CollectResult;
import org.springframework.web.multipart.MultipartFile;

/**
 * 数据导入服务
 */
public interface DataImportService {

    /**
     * 导入Excel数据
     *
     * @param inspectionItemId 检测项目ID
     * @param file            Excel文件
     * @return 导入结果
     */
    CollectResult importExcel(String inspectionItemId, MultipartFile file);
}
