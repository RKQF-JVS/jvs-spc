package cn.bctools.spc.collector.impl;

import cn.bctools.common.exception.BusinessException;
import cn.bctools.spc.collector.IDataCollector;
import cn.bctools.spc.entity.InspectionData;
import cn.bctools.spc.entity.InspectionItem;
import cn.bctools.spc.enums.CollectorType;
import cn.bctools.spc.enums.DataTypeEnum;
import cn.bctools.spc.model.CollectRequest;
import cn.bctools.spc.model.CollectResult;
import cn.bctools.spc.service.InspectionItemService;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Excel 数据采集器（一期实现）
 * <p>支持解析 Xbar-R / I-MR / P图 / C图 四种模板</p>
 * <p>使用无头模式读取，每行数据以 Map&lt;Integer, String&gt; 形式返回（key为列索引）</p>
 *
 * <pre>
 * 新模板表头（第4行），数据从第5行开始：
 * Xbar-R: A产品编号 B工序 C检测项目 D检测时间 E组号 F样本号 G检测值 H批次号 I设备 J检测员
 * I-MR:   A产品编号 B工序 C检测项目 D检测时间 E检测值 F批次号 G设备 H检测员
 * P图:    A产品编号 B工序 C检测项目 D检测时间 E批次号 F抽检数 G不良数 H设备 I检测员
 * C图:    A产品编号 B工序 C检测项目 D检测时间 E检查单位 F缺陷数 G批次号 H设备 I检测员
 * </pre>
 */
@Slf4j
@Component
@AllArgsConstructor
public class ExcelDataCollector implements IDataCollector {

    private final InspectionItemService inspectionItemService;

    @Override
    public CollectorType getType() {
        return CollectorType.EXCEL_IMPORT;
    }

    @Override
    public String getDescription() {
        return "Excel文件导入";
    }

    @Override
    public CollectResult collect(CollectRequest request) {
        InspectionItem item = inspectionItemService.getById(request.getInspectionItemId());
        if (item == null) {
            throw new BusinessException("检测项目不存在");
        }
        DataTypeEnum dataType = item.getDataType();
        if (dataType == null) {
            throw new BusinessException("检测项目未配置数据类型");
        }

        List<InspectionData> dataList = new ArrayList<>();

        CollectResult result = new CollectResult();

        switch (dataType) {
            case VARIABLE_GROUPED -> parseXbarR(request.getFilePath(), dataList, result);
            case VARIABLE_SINGLE -> parseIMr(request.getFilePath(), dataList, result);
            case ATTRIBUTE_P -> parsePChart(request.getFilePath(), dataList, result);
            case ATTRIBUTE_C -> parseCChart(request.getFilePath(), dataList, result);
        }

        dataList.forEach(d -> d.setInspectionItemId(item.getId()));
        result.setTotalCount(result.getSuccessCount() + result.getFailCount());
        request.setRawData(dataList);
        return result;
    }

    // ============ 模板解析 ============

    /**
     * 解析 Xbar-R 模板（一行一样本，不分组，每行存一条记录）
     * <p>分组逻辑由 XbarRCalculator 按 groupIndex 处理</p>
     * <p>列：0产品编号 1工序 2检测项目 3检测时间 4组号 5样本号 6检测值 7批次号 8设备 9检测员</p>
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private void parseXbarR(String filePath, List<InspectionData> dataList, CollectResult result) {
        ReadListener<Map<Integer, String>> listener = new ReadListener<>() {
            @Override
            public void invoke(Map<Integer, String> row, AnalysisContext context) {
                int rowNo = context.readRowHolder().getRowIndex();
                if (rowNo < 4) {
                    return;
                }
                try {
                    if (isBlankRow(row)) {
                        return;
                    }
                    String valueStr = getStr(row, 6);  // 检测值
                    if (StrUtil.isBlank(valueStr)) {
                        return;
                    }
                    InspectionData d = new InspectionData();
                    d.setGroupIndex(getInt(row, 4));   // 组号
                    d.setBatchNo(getStr(row, 7));      // 批次号
                    d.setInspectTime(getTime(row, 3)); // 检测时间
                    d.setSampleCount(1);
                    d.setValuesJson(toJson(List.of(new BigDecimal(valueStr))));
                    dataList.add(d);
                    result.setSuccessCount(result.getSuccessCount() + 1);
                } catch (Exception e) {
                    result.addFail(rowNo, e.getMessage());
                }
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
            }
        };
        EasyExcel.read(filePath).registerReadListener(listener).sheet().doRead();
    }

    /**
     * 解析 I-MR 模板（每行一个单值）
     * <p>列：0产品编号 1工序 2检测项目 3检测时间 4检测值 5批次号 6设备 7检测员</p>
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private void parseIMr(String filePath, List<InspectionData> dataList, CollectResult result) {
        int[] idx = {0};
        ReadListener<Map<Integer, String>> listener = new ReadListener<>() {
            @Override
            public void invoke(Map<Integer, String> row, AnalysisContext context) {
                int rowNo = context.readRowHolder().getRowIndex();
                if (rowNo <= 4) {
                    return;
                }
                try {
                    if (isBlankRow(row)) {
                        return;
                    }
                    String valueStr = getStr(row, 4);  // 检测值
                    if (StrUtil.isBlank(valueStr)) {
                        return;
                    }
                    idx[0]++;
                    InspectionData d = new InspectionData();
                    d.setGroupIndex(idx[0]);
                    d.setBatchNo(getStr(row, 5));
                    d.setInspectTime(getTime(row, 3));
                    List<BigDecimal> samples = new ArrayList<>();
                    samples.add(new BigDecimal(valueStr));
                    d.setSampleCount(1);
                    d.setValuesJson(toJson(samples));
                    dataList.add(d);
                    result.setSuccessCount(result.getSuccessCount() + 1);
                } catch (Exception e) {
                    result.addFail(rowNo, e.getMessage());
                }
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
            }
        };
        EasyExcel.read(filePath).registerReadListener((ReadListener) listener).sheet().doRead();
    }

    /**
     * 解析 P 图模板
     * <p>列：0产品编号 1工序 2检测项目 3检测时间 4批次号 5抽检数 6不良数 7设备 8检测员</p>
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private void parsePChart(String filePath, List<InspectionData> dataList, CollectResult result) {
        int[] idx = {0};
        ReadListener<Map<Integer, String>> listener = new ReadListener<>() {
            @Override
            public void invoke(Map<Integer, String> row, AnalysisContext context) {
                int rowNo = context.readRowHolder().getRowIndex();
                if (rowNo <= 4) {
                    return;
                }
                try {
                    if (isBlankRow(row)) {
                        return;
                    }
                    idx[0]++;
                    InspectionData d = new InspectionData();
                    d.setGroupIndex(idx[0]);
                    d.setBatchNo(getStr(row, 4));       // 批次号
                    d.setInspectTime(getTime(row, 3));   // 检测时间
                    d.setSampleCount(getInt(row, 5));    // 抽检数
                    d.setDefectCount(getInt(row, 6));    // 不良数
                    if (d.getDefectCount() != null && d.getSampleCount() != null
                            && d.getDefectCount() > d.getSampleCount()) {
                        throw new BusinessException("不良数不能大于抽检总数");
                    }
                    dataList.add(d);
                    result.setSuccessCount(result.getSuccessCount() + 1);
                } catch (Exception e) {
                    result.addFail(rowNo, e.getMessage());
                }
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
            }
        };
        EasyExcel.read(filePath).registerReadListener((ReadListener) listener).sheet().doRead();
    }

    /**
     * 解析 C 图模板
     * <p>列：0产品编号 1工序 2检测项目 3检测时间 4检查单位 5缺陷数 6批次号 7设备 8检测员</p>
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private void parseCChart(String filePath, List<InspectionData> dataList, CollectResult result) {
        int[] idx = {0};
        ReadListener<Map<Integer, String>> listener = new ReadListener<>() {
            @Override
            public void invoke(Map<Integer, String> row, AnalysisContext context) {
                int rowNo = context.readRowHolder().getRowIndex();
                if (rowNo <= 4) {
                    return;
                }
                try {
                    if (isBlankRow(row)) {
                        return;
                    }
                    idx[0]++;
                    InspectionData d = new InspectionData();
                    d.setGroupIndex(idx[0]);
                    d.setBatchNo(getStr(row, 6));        // 批次号
                    d.setInspectTime(getTime(row, 3));   // 检测时间
                    d.setDefectCount(getInt(row, 5));    // 缺陷数
                    d.setSampleCount(1);
                    dataList.add(d);
                    result.setSuccessCount(result.getSuccessCount() + 1);
                } catch (Exception e) {
                    result.addFail(rowNo, e.getMessage());
                }
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
            }
        };
        EasyExcel.read(filePath).registerReadListener((ReadListener) listener).sheet().doRead();
    }

    // ============ 工具方法 ============

    private static boolean isBlankRow(Map<Integer, String> row) {
        return row == null || row.isEmpty() || StrUtil.isBlank(getStr(row, 0));
    }

    private static String getStr(Map<Integer, String> row, int idx) {
        String val = row.get(idx);
        return val != null ? val.trim() : "";
    }

    private static Integer getInt(Map<Integer, String> row, int idx) {
        String val = getStr(row, idx);
        return StrUtil.isNotBlank(val) ? Integer.parseInt(val) : null;
    }

    /**
     * 解析检测时间，支持多种格式
     */
    private static LocalDateTime getTime(Map<Integer, String> row, int idx) {
        String val = getStr(row, idx);
        if (StrUtil.isBlank(val)) {
            return null;
        }
        // 尝试 yyyy-MM-dd HH:mm
        try {
            return LocalDateTime.parse(val, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        } catch (Exception ignored) {
        }
        // 尝试 yyyy-MM-dd HH:mm:ss
        try {
            return LocalDateTime.parse(val, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        } catch (Exception ignored) {
        }
        // 尝试 yyyy/MM/dd HH:mm
        try {
            return LocalDateTime.parse(val.replace("/", "-"), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        } catch (Exception ignored) {
        }
        // 尝试纯日期 yyyy-MM-dd
        try {
            return java.time.LocalDate.parse(val, DateTimeFormatter.ofPattern("yyyy-MM-dd")).atStartOfDay();
        } catch (Exception ignored) {
        }
        log.warn("无法解析检测时间: {}", val);
        return null;
    }

    private static String toJson(List<BigDecimal> samples) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < samples.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(samples.get(i).toPlainString());
        }
        return sb.append("]").toString();
    }
}
