package cn.bctools.spc.service;

import cn.bctools.spc.chart.constant.ChartCalcUtils;
import cn.bctools.spc.entity.InspectionData;
import cn.bctools.spc.enums.OverflowStrategyEnum;
import cn.bctools.spc.enums.SamplingMethodEnum;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * 抽样分组引擎
 * <p>
 * 核心逻辑：将散乱的检测数据按维度（时间/批次/顺序）分桶，
 * 每桶数据超过目标数量则按策略截取，不足则丢弃，最终每桶聚合为一条记录。
 * </p>
 *
 * <pre>
 * 示例（BY_TIME，目标5件/组）：
 *   8:00-8:59 有 7 条 → 按 HEAD 策略取前5条 → 输出1组
 *   9:00-9:59 有 3 条 → 不足5条 → 丢弃
 *   10:00-10:59 有 5 条 → 正好 → 输出1组
 * </pre>
 */
@Component
public class SamplingEngine {

    private static final int DEFAULT_GROUP_SIZE = 5;

    /**
     * 执行抽样分组
     *
     * @param dataList         原始数据（每条记录含一个或多个样本值）
     * @param method           抽样方式
     * @param overflowStrategy 超出策略（HEAD=取头部，TAIL=取尾部）
     * @param targetGroupSize  每组目标样本量
     * @return 分组后的数据（每组一条聚合记录，groupIndex 从1递增）
     */
    public List<InspectionData> sample(List<InspectionData> dataList,
                                       SamplingMethodEnum method,
                                       OverflowStrategyEnum overflowStrategy,
                                       Integer targetGroupSize) {
        if (dataList == null || dataList.isEmpty()) {
            return dataList;
        }
        int targetSize = (targetGroupSize == null || targetGroupSize <= 0) ? DEFAULT_GROUP_SIZE : targetGroupSize;
        if (method == null) {
            return dataList;
        }

        switch (method) {
            case BY_TIME -> {
                return sampleByTime(dataList, overflowStrategy, targetSize);
            }
            case BY_BATCH -> {
                return sampleByBatch(dataList, overflowStrategy, targetSize);
            }
            case BY_SEQUENCE -> {
                return sampleBySequence(dataList, overflowStrategy, targetSize);
            }
            case BY_OUTPUT -> {
                return sampleBySequence(dataList, overflowStrategy, targetSize);
            }
            default -> {
                return dataList;
            }
        }
    }

    // ============ 分桶策略 ============

    /**
     * 按时间分组：按检测时间的"小时"分桶（同年同月同日同时为一桶）
     */
    private List<InspectionData> sampleByTime(List<InspectionData> dataList,
                                              OverflowStrategyEnum strategy,
                                              int targetSize) {
        dataList.sort(Comparator.comparing(InspectionData::getInspectTime,
                Comparator.nullsLast(Comparator.naturalOrder())));

        DateTimeFormatter hourKey = DateTimeFormatter.ofPattern("yyyyMMddHH");
        LinkedHashMap<String, List<InspectionData>> buckets = new LinkedHashMap<>();
        for (InspectionData d : dataList) {
            String key = d.getInspectTime() != null ? d.getInspectTime().format(hourKey) : "unknown";
            buckets.computeIfAbsent(key, k -> new ArrayList<>()).add(d);
        }
        return bucketToGroups(buckets, strategy, targetSize);
    }

    /**
     * 按批次分组：同批次号为一桶
     */
    private List<InspectionData> sampleByBatch(List<InspectionData> dataList,
                                               OverflowStrategyEnum strategy,
                                               int targetSize) {
        LinkedHashMap<String, List<InspectionData>> buckets = new LinkedHashMap<>();
        for (InspectionData d : dataList) {
            String key = d.getBatchNo() != null ? d.getBatchNo() : "";
            buckets.computeIfAbsent(key, k -> new ArrayList<>()).add(d);
        }
        return bucketToGroups(buckets, strategy, targetSize);
    }

    /**
     * 按导入顺序分组：每 targetSize 条为一桶
     */
    private List<InspectionData> sampleBySequence(List<InspectionData> dataList,
                                                  OverflowStrategyEnum strategy,
                                                  int targetSize) {
        dataList.sort(Comparator.comparing(InspectionData::getGroupIndex,
                Comparator.nullsLast(Comparator.naturalOrder())));

        LinkedHashMap<String, List<InspectionData>> buckets = new LinkedHashMap<>();
        for (int i = 0; i < dataList.size(); i++) {
            int bucketNo = i / targetSize;
            buckets.computeIfAbsent(String.valueOf(bucketNo), k -> new ArrayList<>()).add(dataList.get(i));
        }
        return bucketToGroups(buckets, strategy, targetSize);
    }

    // ============ 核心分组逻辑 ============

    /**
     * 将桶转换为分组结果
     * <p>每桶：不足目标数量则丢弃，超过则按策略截取，等于则直接保留</p>
     */
    private List<InspectionData> bucketToGroups(LinkedHashMap<String, List<InspectionData>> buckets,
                                                OverflowStrategyEnum strategy,
                                                int targetSize) {
        List<InspectionData> result = new ArrayList<>();
        int groupIndex = 0;

        for (List<InspectionData> bucket : buckets.values()) {
            // 1. 不足目标数量，丢弃该组
            if (bucket.size() < targetSize) {
                continue;
            }
            // 2. 超过目标数量，按策略截取
            List<InspectionData> selected;
            if (bucket.size() > targetSize) {
                selected = switch (strategy) {
                    case HEAD -> new ArrayList<>(bucket.subList(0, targetSize));
                    case TAIL -> new ArrayList<>(bucket.subList(bucket.size() - targetSize, bucket.size()));
                };
            } else {
                selected = bucket;
            }
            // 3. 聚合为一条记录
            groupIndex++;
            result.add(aggregateGroup(selected, groupIndex));
        }
        return result;
    }

    /**
     * 将一组数据聚合为一条 InspectionData
     * <p>valuesJson 包含该组所有样本值</p>
     */
    private InspectionData aggregateGroup(List<InspectionData> group, int groupIndex) {
        InspectionData first = group.get(0);
        InspectionData result = new InspectionData();
        result.setInspectionItemId(first.getInspectionItemId());
        result.setGroupIndex(groupIndex);
        result.setBatchNo(first.getBatchNo());
        result.setInspectTime(first.getInspectTime());

        // 收集所有样本值
        List<BigDecimal> samples = new ArrayList<>();
        for (InspectionData d : group) {
            samples.addAll(ChartCalcUtils.parseValues(d));
        }
        result.setSampleCount(samples.size());
        result.setValuesJson(ChartCalcUtils.toJsonValues(samples));
        return result;
    }
}
