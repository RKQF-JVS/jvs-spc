package cn.bctools.spc.model;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;

@Data
@Accessors(chain = true)
public class Attachment implements Serializable {
    @Serial
    private static final long serialVersionUID = 7053227722831746752L;

    private String fileName;

    private String filePath;
}
