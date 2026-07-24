package cn.bctools.spc.service;

import cn.bctools.spc.entity.Product;
import cn.bctools.spc.vo.TreeVo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 产品服务
 */
public interface ProductService extends IService<Product> {

    /**
     * 获取产品-工序-检测项目树形目录
     */
    List<TreeVo> getTree();
}
