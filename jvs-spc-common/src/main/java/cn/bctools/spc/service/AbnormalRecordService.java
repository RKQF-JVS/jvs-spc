package cn.bctools.spc.service;

import cn.bctools.spc.dto.AbnormalAnalysisDto;
import cn.bctools.spc.dto.AbnormalConfirmDto;
import cn.bctools.spc.entity.AbnormalRecord;
import cn.bctools.spc.model.AbnormalLevelStatistic;
import cn.bctools.spc.vo.AbnormalDashboardStatsVo;
import cn.bctools.spc.vo.AbnormalRecordVo;
import cn.bctools.spc.vo.AbnormalRuleDistributionVo;
import cn.bctools.spc.vo.AbnormalTrendVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * 异常记录服务
 */
public interface AbnormalRecordService extends IService<AbnormalRecord> {

    /**
     * 分页查询异常列表
     *
     * @param page     分页参数
     * @param status   状态（可选）
     * @param productId 产品ID（可选）
     * @return 分页结果
     */
    Page<AbnormalRecordVo> queryPage(Page<AbnormalRecordVo> page, String status, String productId);

    /**
     * 根据检测项ID分页查询异常列表
     *
     * @param page             分页参数
     * @param inspectionItemId 检测项ID
     * @return 分页结果
     */
    Page<AbnormalRecord> pageByInspectionItemId(Page<AbnormalRecord> page, String inspectionItemId, String keyword);

    /**
     * 根据检测项ID查询异常统计（待处理数、处理中数、关闭率、本月新增）
     *
     * @param inspectionItemId 检测项ID
     * @return 统计数据
     */
    Map<String, Object> statsByInspectionItemId(String inspectionItemId);

    /**
     * 异常确认
     */
    void confirm(AbnormalConfirmDto dto);

    /**
     * 异常定位
     */
    void analysis(AbnormalAnalysisDto dto);

    /**
     * 关闭异常工单
     */
    void closeAbnormal(String abnormalRecordId);

    /**
     * 看板指标卡片数据
     *
     * @return 指标卡片VO
     */
    AbnormalDashboardStatsVo dashboardStats();

    /**
     * 当前用户待处理列表（含产品/工序/检测项名称）
     *
     * @return 待处理异常记录VO列表
     */
    List<AbnormalRecordVo> myPendingList();

    /**
     * 近7天异常趋势
     *
     * @return 趋势VO
     */
    AbnormalTrendVo trend();

    /**
     * 触发规则分布（前8条）
     *
     * @return 规则分布列表
     */
    List<AbnormalRuleDistributionVo> ruleDistribution();

    /**
     * 异常等级分布
     *
     * @return 等级统计列表
     */
    List<AbnormalLevelStatistic> levelDistribution();
}
