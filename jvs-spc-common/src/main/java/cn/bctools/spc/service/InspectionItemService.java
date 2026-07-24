package cn.bctools.spc.service;

import cn.bctools.spc.entity.InspectionItem;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 检测项目服务
 */
public interface InspectionItemService extends IService<InspectionItem> {

    /**
     * 根据工序ID查询检测项目列表
     */
    List<InspectionItem> listByProcessId(String processId);

    /**
     * 校验检测项目配置
     *
     * @param item 检测项目
     */
    void validate(InspectionItem item);
}
