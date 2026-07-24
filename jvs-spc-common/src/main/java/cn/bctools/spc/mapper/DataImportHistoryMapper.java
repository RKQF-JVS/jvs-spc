package cn.bctools.spc.mapper;

import cn.bctools.spc.entity.DataImportHistory;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 数据导入历史Mapper
 */
@Mapper
public interface DataImportHistoryMapper extends BaseMapper<DataImportHistory> {
}
