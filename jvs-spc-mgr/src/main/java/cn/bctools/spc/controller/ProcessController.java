package cn.bctools.spc.controller;

import cn.bctools.common.utils.R;
import cn.bctools.spc.dto.ProcessDto;
import cn.bctools.spc.entity.Process;
import cn.bctools.spc.service.ProcessService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 工序管理
 */
@RestController
@RequestMapping("/process")
@AllArgsConstructor
@Tag(name = "工序管理")
public class ProcessController {

    private final ProcessService processService;

    @GetMapping("/list/{productId}")
    @Operation(summary = "根据产品ID查询工序列表")
    public R<List<Process>> list(@PathVariable String productId) {
        return R.ok(processService.list(Wrappers.<Process>lambdaQuery()
                .eq(Process::getProductId, productId)));
    }

    @PostMapping
    @Operation(summary = "新增工序")
    public R<Process> add(@RequestBody ProcessDto dto) {
        Process process = new Process();
        process.setProductId(dto.getProductId())
                .setName(dto.getName())
                .setDescription(dto.getDescription());
        processService.save(process);
        return R.ok(process);
    }

    @PutMapping
    @Operation(summary = "修改工序")
    public R<Boolean> update(@RequestBody ProcessDto dto) {
        Process process = new Process();
        process.setId(dto.getId())
                .setProductId(dto.getProductId())
                .setName(dto.getName())
                .setDescription(dto.getDescription());
        return R.ok(processService.updateById(process));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除工序")
    public R<Boolean> delete(@PathVariable String id) {
        return R.ok(processService.removeById(id));
    }
}
