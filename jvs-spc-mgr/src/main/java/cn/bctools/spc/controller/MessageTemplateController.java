package cn.bctools.spc.controller;

import cn.bctools.common.utils.R;
import cn.bctools.spc.entity.MessageTemplate;
import cn.bctools.spc.service.MessageTemplateService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/message/template")
@Tag(name = "消息模板管理")
@AllArgsConstructor
public class MessageTemplateController {

    private final MessageTemplateService messageTemplateService;

    @GetMapping("/page")
    @Operation(summary = "分页查询消息模板")
    public R<Page<MessageTemplate>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String type) {
        Page<MessageTemplate> page = new Page<>(current, size);
        LambdaQueryWrapper<MessageTemplate> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            wrapper.like(MessageTemplate::getName, name);
        }
        if (type != null && !type.isEmpty()) {
            wrapper.eq(MessageTemplate::getMessageType, type);
        }
        wrapper.orderByDesc(MessageTemplate::getCreateTime);
        return R.ok(messageTemplateService.page(page, wrapper));
    }

    @GetMapping("/list")
    @Operation(summary = "查询全部消息模板（简要列表）")
    public R<List<MessageTemplate>> list() {
        return R.ok(messageTemplateService.listAll());
    }

    @GetMapping("/details/{id}")
    @Operation(summary = "查询消息模板详情")
    public R<MessageTemplate> details(@PathVariable String id) {
        return R.ok(messageTemplateService.getById(id));
    }

    @PostMapping("/save")
    @Operation(summary = "新增消息模板")
    public R<MessageTemplate> save(@RequestBody MessageTemplate template) {
        messageTemplateService.save(template);
        return R.ok(template);
    }

    @PutMapping("/edit")
    @Operation(summary = "修改消息模板")
    public R<Boolean> edit(@RequestBody MessageTemplate template) {
        return R.ok(messageTemplateService.updateById(template));
    }

    @PutMapping("/del/{id}")
    @Operation(summary = "删除消息模板")
    public R<Boolean> del(@PathVariable String id) {
        return R.ok(messageTemplateService.removeById(id));
    }
}
