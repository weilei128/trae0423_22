package com.construction.safety.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.construction.safety.common.Result;
import com.construction.safety.entity.TrainingWorker;
import com.construction.safety.service.TrainingWorkerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/training-worker")
public class TrainingWorkerController {

    @Autowired
    private TrainingWorkerService trainingWorkerService;

    @GetMapping("/page/by-training/{trainingId}")
    public Result<Page<TrainingWorker>> pageByTrainingId(
            @PathVariable Long trainingId,
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size) {
        
        Page<TrainingWorker> page = new Page<>(current, size);
        Page<TrainingWorker> result = trainingWorkerService.pageByTrainingId(page, trainingId);
        return Result.success(result);
    }

    @GetMapping("/page/by-worker/{workerId}")
    public Result<Page<TrainingWorker>> pageByWorkerId(
            @PathVariable Long workerId,
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size) {
        
        Page<TrainingWorker> page = new Page<>(current, size);
        Page<TrainingWorker> result = trainingWorkerService.pageByWorkerId(page, workerId);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<TrainingWorker> getById(@PathVariable Long id) {
        TrainingWorker trainingWorker = trainingWorkerService.getById(id);
        return Result.success(trainingWorker);
    }

    @PostMapping
    public Result<Void> save(@RequestBody TrainingWorker trainingWorker) {
        trainingWorkerService.save(trainingWorker);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody TrainingWorker trainingWorker) {
        trainingWorkerService.updateById(trainingWorker);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        trainingWorkerService.removeById(id);
        return Result.success();
    }
}
