package com.construction.safety.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.construction.safety.common.Result;
import com.construction.safety.entity.CheckItem;
import com.construction.safety.service.CheckItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/check-item")
public class CheckItemController {

    @Autowired
    private CheckItemService checkItemService;

    @GetMapping("/page")
    public Result<Page<CheckItem>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Long pointId,
            @RequestParam(required = false) String itemName) {
        
        Page<CheckItem> page = new Page<>(current, size);
        Page<CheckItem> result = checkItemService.pageWithPoint(page, pointId, itemName);
        return Result.success(result);
    }

    @GetMapping("/list/{pointId}")
    public Result<List<CheckItem>> listByPointId(@PathVariable Long pointId) {
        List<CheckItem> list = checkItemService.getByPointId(pointId);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<CheckItem> getById(@PathVariable Long id) {
        CheckItem item = checkItemService.getById(id);
        return Result.success(item);
    }

    @PostMapping
    public Result<Void> save(@RequestBody CheckItem item) {
        checkItemService.save(item);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody CheckItem item) {
        checkItemService.updateById(item);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        checkItemService.removeById(id);
        return Result.success();
    }
}
