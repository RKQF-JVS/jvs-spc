package cn.bctools.spc.service.impl;

import cn.bctools.common.exception.BusinessException;
import cn.bctools.spc.entity.FixedControlLimit;
import cn.bctools.spc.entity.InspectionItem;
import cn.bctools.spc.mapper.FixedControlLimitMapper;
import cn.bctools.spc.service.FixedControlLimitService;
import cn.bctools.spc.service.InspectionItemService;
import cn.bctools.spc.service.MessageNotifyService;
import cn.bctools.spc.vo.ControlLimitSnapshot;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 固化控制限服务实现
 */
@Service
@AllArgsConstructor
public class FixedControlLimitServiceImpl extends ServiceImpl<FixedControlLimitMapper, FixedControlLimit>
        implements FixedControlLimitService {

    private final InspectionItemService inspectionItemService;
    private final MessageNotifyService messageNotifyService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void fixLimits(String inspectionItemId) {
        InspectionItem item = inspectionItemService.getById(inspectionItemId);
        if (item == null) {
            throw new BusinessException("检测项目不存在");
        }

        // 从检测项读取已计算的控制限快照
        List<ControlLimitSnapshot> snapshots = item.getControlLimits();
        if (snapshots == null || snapshots.isEmpty()) {
            throw new BusinessException("检测项暂无控制限数据，请先导入数据");
        }

        removeFixLimits(inspectionItemId);

        List<FixedControlLimit> limits = new ArrayList<>();
        // 保存每个子图的控制限
        for (ControlLimitSnapshot snapshot : snapshots) {
            FixedControlLimit limit = new FixedControlLimit();
            limit.setInspectionItemId(inspectionItemId);
            limit.setSubChartName(snapshot.getSubChartName());
            limit.setCl(snapshot.getCl());
            limit.setUcl(snapshot.getUcl());
            limit.setLcl(snapshot.getLcl());
            limits.add( limit);

        }
        saveBatch(limits);

        inspectionItemService.update(new LambdaUpdateWrapper<InspectionItem>()
                .eq(InspectionItem::getId,inspectionItemId)
                .set(InspectionItem::getFixedLimitIs,Boolean.TRUE));

        // 发送控制限固化通知
        Map<String, Object> params = new HashMap<>();
        params.put("itemName", item.getName());
        params.put("occurTime", LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        messageNotifyService.notifyFixed(inspectionItemId, params);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfixLimits(String inspectionItemId) {
        removeFixLimits(inspectionItemId);
        inspectionItemService.update(new LambdaUpdateWrapper<InspectionItem>()
                .eq(InspectionItem::getId,inspectionItemId)
                .set(InspectionItem::getFixedLimitIs,Boolean.FALSE));
    }

    private void removeFixLimits(String inspectionItemId){
        remove(Wrappers.<FixedControlLimit>lambdaQuery()
                .eq(FixedControlLimit::getInspectionItemId, inspectionItemId));
    }

    @Override
    public List<FixedControlLimit> getByInspectionItem(String inspectionItemId) {
        return list(Wrappers.<FixedControlLimit>lambdaQuery()
                .eq(FixedControlLimit::getInspectionItemId, inspectionItemId));
    }

    @Override
    public boolean isFixed(String inspectionItemId) {
        InspectionItem inspectionItem = inspectionItemService.getById(inspectionItemId);
        if (inspectionItem == null) {
            return false;
        }
        return inspectionItem.getFixedLimitIs();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void manualFixLimits(String inspectionItemId, List<FixedControlLimit> limits) {
        InspectionItem item = inspectionItemService.getById(inspectionItemId);
        if (item == null) {
            throw new BusinessException("检测项目不存在");
        }
        removeFixLimits(inspectionItemId);
        if(CollectionUtils.isEmpty( limits)){
            return;
        }
        // 保存用户指定的控制限
        for (FixedControlLimit limit : limits) {
            limit.setId(null);
            limit.setInspectionItemId(inspectionItemId);
        }
        saveBatch(limits);
    }
}
