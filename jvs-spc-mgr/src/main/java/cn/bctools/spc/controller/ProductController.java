package cn.bctools.spc.controller;

import cn.bctools.common.utils.R;
import cn.bctools.spc.dto.ProductDto;
import cn.bctools.spc.entity.Product;
import cn.bctools.spc.service.ProductService;
import cn.bctools.spc.vo.TreeVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 产品管理
 */
@RestController
@RequestMapping("/product")
@AllArgsConstructor
@Tag(name = "产品管理")
public class ProductController {

    private final ProductService productService;

    @GetMapping("/tree")
    @Operation(summary = "获取产品-工序-检测项目树形目录")
    public R<List<TreeVo>> getTree() {
        return R.ok(productService.getTree());
    }

    @GetMapping("/list")
    @Operation(summary = "产品列表")
    public R<List<Product>> list() {
        return R.ok(productService.list());
    }

    @PostMapping
    @Operation(summary = "新增产品")
    public R<Product> add(@RequestBody ProductDto dto) {
        Product product = new Product();
        product.setName(dto.getName())
                .setDescription(dto.getDescription());
        productService.save(product);
        return R.ok(product);
    }

    @PutMapping
    @Operation(summary = "修改产品")
    public R<Boolean> update(@RequestBody ProductDto dto) {
        Product product = new Product();
        product.setId(dto.getId())
                .setName(dto.getName())
                .setDescription(dto.getDescription());
        return R.ok(productService.updateById(product));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除产品")
    public R<Boolean> delete(@PathVariable String id) {
        return R.ok(productService.removeById(id));
    }
}
