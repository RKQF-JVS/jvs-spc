package cn.bctools.spc.service.impl;

import cn.bctools.spc.entity.AbnormalRecord;
import cn.bctools.spc.entity.InspectionItem;
import cn.bctools.spc.enums.AbnormalStatusEnum;
import cn.bctools.spc.service.*;
import cn.bctools.spc.vo.OverviewDashboardVo;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 看板服务实现
 */
@Service
@AllArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final ProductService productService;
    private final InspectionItemService inspectionItemService;
    private final InspectionDataService inspectionDataService;
    private final AbnormalRecordService abnormalRecordService;

    @Override
    public OverviewDashboardVo getOverview() {
        OverviewDashboardVo vo = new OverviewDashboardVo();
        vo.setProductCount(productService.count());
        vo.setItemCount(inspectionItemService.count());
        vo.setDataCount(inspectionDataService.count());

        // 异常统计
        Map<String, Object> abnormalStats = new HashMap<>();
        abnormalStats.put("total", abnormalRecordService.count());
        abnormalStats.put("pending", abnormalRecordService.count(
                Wrappers.<AbnormalRecord>lambdaQuery().eq(AbnormalRecord::getStatus, AbnormalStatusEnum.PENDING)));
        abnormalStats.put("processing", abnormalRecordService.count(
                Wrappers.<AbnormalRecord>lambdaQuery().eq(AbnormalRecord::getStatus, AbnormalStatusEnum.PROCESSING)));
        abnormalStats.put("closed", abnormalRecordService.count(
                Wrappers.<AbnormalRecord>lambdaQuery().eq(AbnormalRecord::getStatus, AbnormalStatusEnum.CLOSED)));
        vo.setAbnormalStats(abnormalStats);

        // 数据类型分布
        List<InspectionItem> items = inspectionItemService.list();
        Map<String, Long> dataTypeDist = items.stream()
                .filter(i -> i.getDataType() != null)
                .collect(Collectors.groupingBy(i -> i.getDataType().getCode(), Collectors.counting()));
        vo.setDataTypeDistribution(dataTypeDist);

        return vo;
    }
}
