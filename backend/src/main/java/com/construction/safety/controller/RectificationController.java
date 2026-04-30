package com.construction.safety.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.construction.safety.common.Result;
import com.construction.safety.entity.Rectification;
import com.construction.safety.service.RectificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rectification")
public class RectificationController {

    @Autowired
    private RectificationService rectificationService;

    @GetMapping("/page")
    public Result<Page<Rectification>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Long hazardId) {
        
        Page<Rectification> page = new Page<>(current, size);
        Page<Rectification> result = rectificationService.pageByHazardId(page, hazardId);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Rectification> getById(@PathVariable Long id) {
        Rectification rectification = rectificationService.getById(id);
        return Result.success(rectification);
    }

    @PostMapping
    public Result<Void> save(@RequestBody Rectification rectification) {
        rectificationService.save(rectification);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Rectification rectification) {
        rectificationService.updateById(rectification);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        rectificationService.removeById(id);
        return Result.success();
    }
}
