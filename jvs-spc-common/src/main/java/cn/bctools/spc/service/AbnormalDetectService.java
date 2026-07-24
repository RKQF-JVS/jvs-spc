package cn.bctools.spc.service;

import cn.bctools.spc.entity.InspectionData;
import cn.bctools.spc.enums.AbnormalRuleEnum;
import cn.bctools.spc.model.ChartResult;

import java.util.List;

/**
 * 异常检测服务
 * <p>将控制图计算与判异规则串联，识别异常点</p>
 */
public interface AbnormalDetectService {

    /**
     * 对控制图结果执行判异，返回带有异常标记的结果
     *
     * @param chartResult 控制图计算结果
     * @param ruleCodes   启用的规则编号列表
     * @return 处理后的结果（ChartPoint中已标记abnormal和violatedRules）
     */
    ChartResult detect(String inspectionItemId, ChartResult chartResult, List<AbnormalRuleEnum> ruleCodes);

    /**
     * 针对新导入的数据执行异常检测，多个异常点合并为一条异常记录
     *
     * @param inspectionItemId 检测项目ID
     * @param newDataList       本次新导入的检测数据
     * @return 是否发现异常（true=已生成一条异常记录）
     */
    boolean detectForNewData(String inspectionItemId, List<InspectionData> newDataList);
}
