package cn.bctools.spc.service;

import cn.bctools.spc.entity.FixedControlLimit;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 固化控制限服务
 */
public interface FixedControlLimitService extends IService<FixedControlLimit> {

    /**
     * 固化控制限（基于当前计算结果）
     *
     * @param inspectionItemId 检测项目ID
     */
    void fixLimits(String inspectionItemId);

    /**
     * 解除固化（删除已固化的控制限）
     *
     * @param inspectionItemId 检测项目ID
     */
    void unfixLimits(String inspectionItemId);

    /**
     * 查询已固化的控制限
     *
     * @param inspectionItemId 检测项目ID
     * @return 固化控制限列表（按子图分）
     */
    List<FixedControlLimit> getByInspectionItem(String inspectionItemId);

    /**
     * 是否已固化
     *
     * @param inspectionItemId 检测项目ID
     * @return true=已固化
     */
    boolean isFixed(String inspectionItemId);

    /**
     * 手动固化控制限（用户指定UCL/CL/LCL）
     *
     * @param inspectionItemId 检测项目ID
     * @param limits           控制限列表（子图名称+UCL/CL/LCL）
     */
    void manualFixLimits(String inspectionItemId, List<FixedControlLimit> limits);
}
