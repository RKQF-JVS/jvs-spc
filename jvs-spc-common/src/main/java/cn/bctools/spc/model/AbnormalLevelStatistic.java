package cn.bctools.spc.model;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class AbnormalLevelStatistic {

    private String name;

    private Long count;
}
