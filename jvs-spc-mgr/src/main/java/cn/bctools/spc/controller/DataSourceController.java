package cn.bctools.spc.controller;

import cn.bctools.common.utils.R;
import cn.bctools.spc.entity.DataSource;
import cn.bctools.spc.service.DataSourceService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 数据源配置管理
 */
@RestController
@RequestMapping("/datasource")
@AllArgsConstructor
@Tag(name = "数据源配置")
public class DataSourceController {

    private final DataSourceService dataSourceService;

    @GetMapping("/list/{inspectionItemId}")
    @Operation(summary = "根据检测项目查询数据源列表")
    public R<List<DataSource>> list(@PathVariable String inspectionItemId) {
        return R.ok(dataSourceService.list(Wrappers.<DataSource>lambdaQuery()
                .eq(DataSource::getInspectionItemId, inspectionItemId)));
    }

    @PostMapping
    @Operation(summary = "新增数据源")
    public R<DataSource> add(@RequestBody DataSource dataSource) {
        dataSourceService.save(dataSource);
        return R.ok(dataSource);
    }

    @PutMapping
    @Operation(summary = "修改数据源")
    public R<Boolean> update(@RequestBody DataSource dataSource) {
        return R.ok(dataSourceService.updateById(dataSource));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除数据源")
    public R<Boolean> delete(@PathVariable String id) {
        return R.ok(dataSourceService.removeById(id));
    }
}
