package cn.bctools.spc.mapper;

import cn.bctools.database.handler.Fastjson2TypeHandler;
import cn.bctools.spc.entity.AbnormalRecord;
import cn.bctools.spc.model.AbnormalLevelStatistic;
import cn.bctools.spc.vo.AbnormalRecordVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 异常记录 Mapper
 */
@Mapper
public interface AbnormalRecordMapper extends BaseMapper<AbnormalRecord> {

    /**
     * 分页查询（含产品/工序/检测项目名称）
     */
    @Select("""
            <script>
            SELECT r.*,
                   p.id AS productId,
                   p.name AS productName,
                   pr.name AS processName,
                   i.name AS inspectionItemName,
                   i.data_type AS dataType
            FROM spc_abnormal_record r
            LEFT JOIN spc_inspection_item i ON r.inspection_item_id = i.id
            LEFT JOIN spc_process pr ON i.process_id = pr.id
            LEFT JOIN spc_product p ON pr.product_id = p.id
            WHERE r.del_flag = 0
            <if test="status != null and status != ''">
                AND r.status = #{status}
            </if>
            <if test="productId != null and productId != ''">
                AND p.id = #{productId}
            </if>
            ORDER BY r.create_time DESC
            </script>
            """)
    @Results(value = {
            @Result(property = "abnormalRules", column = "abnormal_rules",typeHandler = Fastjson2TypeHandler.class),
            @Result(property = "rootCause", column = "root_cause",typeHandler = Fastjson2TypeHandler.class),
            @Result(property = "affectScope", column = "affect_scope",typeHandler = Fastjson2TypeHandler.class)
    })
    IPage<AbnormalRecordVo> queryPageWithNames(
            IPage<AbnormalRecordVo> page,
            @Param("status") String status,
            @Param("productId") String productId
    );


    @Select("""
        SELECT
            abnormal_level AS name,
            count(1) AS count
        FROM
            spc_abnormal_record
        WHERE
            handler_id = #{userId}
        GROUP BY
            abnormal_level
    """)
    List<AbnormalLevelStatistic> statisticLevelCount(@Param("userId") String userId);

    /**
     * 查询当前用户待处理列表（含产品/工序/检测项名称）
     */
    @Select("""
            SELECT r.*,
                   p.id AS productId,
                   p.name AS productName,
                   pr.name AS processName,
                   i.name AS inspectionItemName,
                   i.data_type AS dataType
            FROM spc_abnormal_record r
            LEFT JOIN spc_inspection_item i ON r.inspection_item_id = i.id
            LEFT JOIN spc_process pr ON i.process_id = pr.id
            LEFT JOIN spc_product p ON pr.product_id = p.id
            WHERE r.del_flag = 0
              AND r.handler_id = #{userId}
              AND r.status != 'CLOSED'
            ORDER BY r.create_time DESC
            LIMIT 10
            """)
    @Results(value = {
            @Result(property = "abnormalRules", column = "abnormal_rules",typeHandler = Fastjson2TypeHandler.class),
            @Result(property = "rootCause", column = "root_cause",typeHandler = Fastjson2TypeHandler.class),
            @Result(property = "affectScope", column = "affect_scope",typeHandler = Fastjson2TypeHandler.class)
    })
    List<AbnormalRecordVo> selectMyPendingList(@Param("userId") String userId);

}
