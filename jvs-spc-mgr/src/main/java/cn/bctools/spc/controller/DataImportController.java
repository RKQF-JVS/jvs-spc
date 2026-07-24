package cn.bctools.spc.controller;

import cn.bctools.common.utils.R;
import cn.bctools.spc.model.CollectResult;
import cn.bctools.spc.service.DataImportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 数据导入管理
 */
@RestController
@RequestMapping("/data/import")
@AllArgsConstructor
@Tag(name = "数据导入管理")
public class DataImportController {

    private final DataImportService dataImportService;

    @PostMapping("/excel/{inspectionItemId}")
    @Operation(summary = "导入Excel数据")
    public R<CollectResult> importExcel(@PathVariable String inspectionItemId,
                                        @RequestParam("file") MultipartFile file) {
        return R.ok(dataImportService.importExcel(inspectionItemId, file));
    }
}
