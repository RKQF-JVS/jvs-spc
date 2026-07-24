package cn.bctools.spc.service.impl;

import cn.bctools.common.exception.BusinessException;
import cn.bctools.spc.entity.InspectionItem;
import cn.bctools.spc.mapper.InspectionItemMapper;
import cn.bctools.spc.service.InspectionItemService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 检测项目服务实现
 */
@Service
public class InspectionItemServiceImpl extends ServiceImpl<InspectionItemMapper, InspectionItem> implements InspectionItemService {

    @Override
    public List<InspectionItem> listByProcessId(String processId) {
        return list(Wrappers.<InspectionItem>lambdaQuery()
                .eq(InspectionItem::getProcessId, processId));
    }

    @Override
    public void validate(InspectionItem item) {
        // 名称不能为空
        if (item.getName() == null || item.getName().trim().isEmpty()) {
            throw new BusinessException("检测项目名称不能为空");
        }
        // 数据类型不能为空
        if (item.getDataType() == null) {
            throw new BusinessException("数据类型不能为空");
        }
        // 规格限校验：USL > 目标值 > LSL
        if (item.getUsl() != null && item.getLsl() != null) {
            if (item.getUsl().compareTo(item.getLsl()) <= 0) {
                throw new BusinessException("规格上限(USL)必须大于规格下限(LSL)");
            }
            if (item.getTargetValue() != null) {
                if (item.getTargetValue().compareTo(item.getLsl()) < 0
                        || item.getTargetValue().compareTo(item.getUsl()) > 0) {
                    throw new BusinessException("目标值必须在LSL和USL之间");
                }
            }
        }
    }
}
