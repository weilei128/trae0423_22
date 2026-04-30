package com.construction.safety.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.construction.safety.common.Result;
import com.construction.safety.entity.Training;
import com.construction.safety.service.TrainingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/training")
public class TrainingController {

    @Autowired
    private TrainingService trainingService;

    @GetMapping("/page")
    public Result<Page<Training>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String trainingName,
            @RequestParam(required = false) String trainingType,
            @RequestParam(required = false) Integer status) {
        
        Page<Training> page = new Page<>(current, size);
        Page<Training> result = trainingService.pageWithDetails(page, trainingName, trainingType, status);
        return Result.success(result);
    }

    @GetMapping("/list")
    public Result<List<Training>> list() {
        LambdaQueryWrapper<Training> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Training::getCreateTime);
        List<Training> list = trainingService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Training> getById(@PathVariable Long id) {
        Training training = trainingService.getById(id);
        return Result.success(training);
    }

    @PostMapping
    public Result<Void> save(@RequestBody Training training) {
        trainingService.save(training);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Training training) {
        trainingService.updateById(training);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        trainingService.removeById(id);
        return Result.success();
    }
}
