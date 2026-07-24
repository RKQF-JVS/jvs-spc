package cn.bctools.spc.controller;

import cn.bctools.common.exception.BusinessException;
import cn.bctools.common.utils.R;
import cn.bctools.spc.enums.DataTypeEnum;
import cn.bctools.spc.service.DashboardService;
import cn.bctools.spc.vo.OverviewDashboardVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 看板与模板下载
 */
@RestController
@RequestMapping("/dashboard")
@AllArgsConstructor
@Tag(name = "看板与模板")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/overview")
    @Operation(summary = "总览看板")
    public R<OverviewDashboardVo> overview() {
        return R.ok(dashboardService.getOverview());
    }

    @GetMapping("/template/{type}")
    @Operation(summary = "下载Excel模板")
    public void downloadTemplate(@PathVariable DataTypeEnum type,
                                 HttpServletResponse response) {
        String fileName = switch (type) {
            case VARIABLE_GROUPED -> "分组计量型模板.xlsx";
            case VARIABLE_SINGLE -> "单值计量型模板.xlsx";
            case ATTRIBUTE_P -> "不良率型模板.xlsx";
            case ATTRIBUTE_C -> "缺陷数型模板.xlsx";
        };

        // 模板文件位于项目根目录 templates/ 下
        String templateDir = "/templates/";
        File file = new File(templateDir + fileName);
        if (!file.exists()) {
            throw new BusinessException("模板文件不存在: " + fileName);
        }
        try (InputStream is = new FileInputStream(file); OutputStream os = response.getOutputStream()) {
            response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
            response.setHeader(HttpHeaders.CONTENT_DISPOSITION,
                    "attachment;filename=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8));
            byte[] buffer = new byte[4096];
            int len;
            while ((len = is.read(buffer)) != -1) {
                os.write(buffer, 0, len);
            }
            os.flush();
        } catch (Exception e) {
            e.printStackTrace();
            throw new BusinessException("模板下载失败: " + e.getMessage());
        }
    }
}
