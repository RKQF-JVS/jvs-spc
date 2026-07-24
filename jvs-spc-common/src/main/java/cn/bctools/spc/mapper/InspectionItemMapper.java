package cn.bctools.spc.mapper;

import cn.bctools.spc.entity.InspectionItem;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 检测项目 Mapper
 */
@Mapper
public interface InspectionItemMapper extends BaseMapper<InspectionItem> {
}
