package cn.bctools.spc.vo;

import cn.bctools.spc.entity.AbnormalRecord;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 异常记录VO（含关联的产品/工序/检测项目名称）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AbnormalRecordVo extends AbnormalRecord {
    private String productId;
    private String productName;
    private String processName;
    private String inspectionItemName;
    private String dataType;
}
