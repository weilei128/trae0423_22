package com.construction.safety.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.construction.safety.common.Result;
import com.construction.safety.entity.Worker;
import com.construction.safety.service.WorkerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/worker")
public class WorkerController {

    @Autowired
    private WorkerService workerService;

    @GetMapping("/page")
    public Result<Page<Worker>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long teamId,
            @RequestParam(required = false) Integer certificateStatus) {
        
        Page<Worker> page = new Page<>(current, size);
        Page<Worker> result = workerService.pageWithTeam(page, name, teamId, certificateStatus);
        return Result.success(result);
    }

    @GetMapping("/list")
    public Result<List<Worker>> list() {
        LambdaQueryWrapper<Worker> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Worker::getStatus, 1).orderByAsc(Worker::getName);
        List<Worker> list = workerService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Worker> getById(@PathVariable Long id) {
        Worker worker = workerService.getById(id);
        return Result.success(worker);
    }

    @PostMapping
    public Result<Void> save(@RequestBody Worker worker) {
        workerService.save(worker);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Worker worker) {
        workerService.updateById(worker);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        workerService.removeById(id);
        return Result.success();
    }

    @PostMapping("/update-certificate-status")
    public Result<Void> updateCertificateStatus() {
        workerService.updateCertificateStatus();
        return Result.success();
    }
}
