package cn.bctools.spc.service.impl;

import cn.bctools.common.exception.BusinessException;
import cn.bctools.database.util.IdGenerator;
import cn.bctools.oss.dto.BaseFile;
import cn.bctools.oss.template.OssTemplate;
import cn.bctools.spc.chart.ControlChartRegistry;
import cn.bctools.spc.collector.DataCollectorRegistry;
import cn.bctools.spc.collector.IDataCollector;
import cn.bctools.spc.entity.DataImportHistory;
import cn.bctools.spc.entity.InspectionData;
import cn.bctools.spc.entity.InspectionItem;
import cn.bctools.spc.enums.CollectorType;
import cn.bctools.spc.enums.DataTypeEnum;
import cn.bctools.spc.model.CollectRequest;
import cn.bctools.spc.model.CollectResult;
import cn.bctools.spc.service.*;
import cn.hutool.core.io.FileUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 数据导入服务实现
 */
@Slf4j
@Service
@AllArgsConstructor
public class DataImportServiceImpl implements DataImportService {

    private final DataCollectorRegistry collectorRegistry;
    private final InspectionItemService inspectionItemService;
    private final InspectionDataService inspectionDataService;
    private final SamplingEngine samplingEngine;
    private final FixedControlLimitService fixedControlLimitService;
    private final AbnormalDetectService abnormalDetectService;
    private final ControlChartRegistry chartRegistry;
    private final OssTemplate ossTemplate;
    private final DataImportHistoryService dataImportHistoryService;
    private final String tempDir = "/temp/spc/";

    @Override
    @Transactional(rollbackFor = Exception.class)
    @SuppressWarnings("unchecked")
    public CollectResult importExcel(String inspectionItemId, MultipartFile file) {
        // 1. 校验
        InspectionItem item = inspectionItemService.getById(inspectionItemId);
        if (item == null) {
            throw new BusinessException("检测项目不存在");
        }

        // 2. 保存临时文件（用于采集器解析）
        File tempFile;
        String suffix = file.getOriginalFilename() != null
                ? file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf("."))
                : ".xlsx";
        tempFile = FileUtil.file(tempDir + "spc_import_" + inspectionItemId + "_" + IdGenerator.getIdStr() + suffix);

        try {
            FileUtil.writeFromStream(file.getInputStream(), tempFile);
        } catch (IOException e) {
            tempFile.delete();
            log.error("临时文件保存失败", e);
        }

        // 3. 上传文件到OSS/MinIO（永久保存）
        BaseFile baseFile = null;
        try {
            baseFile = ossTemplate.putFile(
                    "/spc/import/",
                    file.getOriginalFilename(),
                    file.getInputStream()
            );
        } catch (Exception e) {
            log.error("文件上传OSS失败，不影响导入流程", e);
        }

        // 4. 调用采集器解析
        CollectRequest request = new CollectRequest();
        request.setInspectionItemId(inspectionItemId);
        request.setSourceType(CollectorType.EXCEL_IMPORT);
        request.setFilePath(tempFile.getAbsolutePath());

        IDataCollector collector = collectorRegistry.get(CollectorType.EXCEL_IMPORT);
        CollectResult result = collector.collect(request);

        if (result.getSuccessCount() == 0) {
            // 即使导入失败也记录历史
            saveImportHistory(inspectionItemId, baseFile, result, "FAIL");
            return result;
        }

        // 6. 抽样分组（仅计量型-分组数据需要抽样）
        List<InspectionData> dataList = (List<InspectionData>) request.getRawData();
        if (item.getDataType() == DataTypeEnum.VARIABLE_GROUPED) {
            dataList = samplingEngine.sample(dataList, item.getSamplingMethod(),
                    item.getOverflowStrategy(), parseGroupSize(item.getSamplingConfig()));
        }
        // 7. 批量保存
        inspectionDataService.saveBatch(dataList);
        try {
            boolean hasAbnormal = abnormalDetectService.detectForNewData(inspectionItemId, dataList);
            if (hasAbnormal) {
                log.info("检测项目[{}]新数据导入后发现异常，已自动生成异常记录", inspectionItemId);
            }
        } catch (Exception e) {
            log.error("检测项目[{}]自动异常检测失败", inspectionItemId, e);
        }



        // 9. 记录导入历史
        String status = result.getFailCount() > 0 ? "PARTIAL" : "SUCCESS";
        saveImportHistory(inspectionItemId, baseFile, result, status);

        log.info("检测项目[{}]导入完成，成功{}条，失败{}条", inspectionItemId, result.getSuccessCount(), result.getFailCount());
        return result;
    }

    /**
     * 保存导入历史记录
     */
    private void saveImportHistory(String inspectionItemId, BaseFile file,
                                   CollectResult result, String status) {
        try {
            DataImportHistory history = new DataImportHistory();
            history.setInspectionItemId(inspectionItemId);
            history.setFileName(file.getOriginalName());
            history.setFilePath(file.getFileName());
            history.setFileSize(file.getSize());
            history.setTotalCount(result.getTotalCount());
            history.setSuccessCount(result.getSuccessCount());
            history.setFailCount(result.getFailCount());
            history.setCollectTime(LocalDateTime.now());
            history.setStatus(status);
            dataImportHistoryService.save(history);
        } catch (Exception e) {
            log.error("保存导入历史失败", e);
        }
    }

    /**
     * 从抽样配置中解析每组数量（如"每小时5件"返回5）
     */
    private Integer parseGroupSize(String config) {
        if (config == null || config.trim().isEmpty()) {
            return null;
        }
        // 提取数字
        String num = config.replaceAll("[^0-9]", "");
        return num.isEmpty() ? null : Integer.parseInt(num);
    }
}
