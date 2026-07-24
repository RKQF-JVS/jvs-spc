package cn.bctools.spc.service.impl;

import cn.bctools.spc.entity.InspectionItem;
import cn.bctools.spc.entity.Process;
import cn.bctools.spc.entity.Product;
import cn.bctools.spc.mapper.InspectionItemMapper;
import cn.bctools.spc.mapper.ProcessMapper;
import cn.bctools.spc.mapper.ProductMapper;
import cn.bctools.spc.service.ProductService;
import cn.bctools.spc.vo.TreeVo;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 产品服务实现
 */
@Service
@AllArgsConstructor
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    private final ProcessMapper processMapper;
    private final InspectionItemMapper inspectionItemMapper;

    @Override
    public List<TreeVo> getTree() {
        // 查询所有产品
        List<Product> products = list();
        List<Process> processes = processMapper.selectList(Wrappers.emptyWrapper());
        List<InspectionItem> items = inspectionItemMapper.selectList(Wrappers.emptyWrapper());


        // 工序按产品ID分组
        Map<String, List<Process>> processMap = processes.stream()
                .collect(Collectors.groupingBy(Process::getProductId));
        // 检测项目按工序ID分组
        Map<String, List<InspectionItem>> itemMap = items.stream()
                .collect(Collectors.groupingBy(InspectionItem::getProcessId));

        List<TreeVo> tree = new ArrayList<>();
        for (Product product : products) {
            TreeVo productNode = new TreeVo();
            productNode.setId(product.getId());
            productNode.setName(product.getName());
            productNode.setType("PRODUCT");

            // 子工序
            List<Process> childProcesses = processMap.getOrDefault(product.getId(), new ArrayList<>());
            List<TreeVo> processNodes = new ArrayList<>();
            for (Process process : childProcesses) {
                TreeVo processNode = new TreeVo();
                processNode.setId(process.getId());
                processNode.setParentId(product.getId());
                processNode.setName(process.getName());
                processNode.setType("PROCESS");

                // 子检测项目
                List<InspectionItem> childItems = itemMap.getOrDefault(process.getId(), new ArrayList<>());
                List<TreeVo> itemNodes = new ArrayList<>();
                for (InspectionItem item : childItems) {
                    TreeVo itemNode = new TreeVo();
                    itemNode.setId(item.getId());
                    itemNode.setParentId(process.getId());
                    itemNode.setName(item.getName());
                    itemNode.setType("ITEM");
                    itemNode.setRuntimeStatus(item.getRuntimeStatus());
                    itemNodes.add(itemNode);
                }
                processNode.setChildren(itemNodes);
                processNodes.add(processNode);
            }
            productNode.setChildren(processNodes);
            tree.add(productNode);
        }
        return tree;
    }
}
