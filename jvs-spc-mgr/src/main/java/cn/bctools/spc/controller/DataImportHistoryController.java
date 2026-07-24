package cn.bctools.spc.controller;

import cn.bctools.common.exception.BusinessException;
import cn.bctools.common.utils.R;
import cn.bctools.oss.template.OssTemplate;
import cn.bctools.spc.entity.DataImportHistory;
import cn.bctools.spc.service.DataImportHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.List;

/**
 * 数据导入历史
 */
@RestController
@RequestMapping("/data/import/history")
@AllArgsConstructor
@Tag(name = "数据导入历史")
public class DataImportHistoryController {

    private final DataImportHistoryService dataImportHistoryService;
    private final OssTemplate ossTemplate;

    @GetMapping("/list/{inspectionItemId}")
    @Operation(summary = "查询检测项的导入历史")
    public R<List<DataImportHistory>> list(@PathVariable String inspectionItemId) {
        return R.ok(dataImportHistoryService.listByInspectionItemId(inspectionItemId));
    }

    @GetMapping("/download/{id}")
    @Operation(summary = "下载导入的历史文件")
    public void download(@PathVariable String id, HttpServletResponse response) {
        DataImportHistory history = dataImportHistoryService.getById(id);
        if (history == null) {
            throw new BusinessException("导入记录不存在");
        }
        if (history.getFilePath() == null || history.getFilePath().isEmpty()) {
            throw new BusinessException("该记录无文件可下载");
        }
        try (InputStream inputStream = ossTemplate.getObject(history.getFilePath());
             OutputStream outputStream = response.getOutputStream()) {
            String fileName = history.getFileName() != null ? history.getFileName() : "download.xlsx";
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, "UTF-8"));
            byte[] buffer = new byte[4096];
            int len;
            while ((len = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, len);
            }
            outputStream.flush();
        } catch (Exception e) {
            throw new BusinessException("文件下载失败: " + e.getMessage());
        }
    }
}
