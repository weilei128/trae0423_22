package com.construction.safety.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.construction.safety.common.Result;
import com.construction.safety.entity.InspectionTask;
import com.construction.safety.service.InspectionTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/inspection-task")
public class InspectionTaskController {

    @Autowired
    private InspectionTaskService inspectionTaskService;

    @GetMapping("/page")
    public Result<Page<InspectionTask>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String taskName,
            @RequestParam(required = false) Long pointId,
            @RequestParam(required = false) Long inspectorId,
            @RequestParam(required = false) Integer status) {
        
        Page<InspectionTask> page = new Page<>(current, size);
        Page<InspectionTask> result = inspectionTaskService.pageWithDetails(page, taskName, pointId, inspectorId, status);
        return Result.success(result);
    }

    @GetMapping("/code")
    public Result<Map<String, String>> generateCode() {
        String code = inspectionTaskService.generateTaskCode();
        Map<String, String> result = new HashMap<>();
        result.put("taskCode", code);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<InspectionTask> getById(@PathVariable Long id) {
        InspectionTask task = inspectionTaskService.getById(id);
        return Result.success(task);
    }

    @PostMapping
    public Result<Void> save(@RequestBody InspectionTask task) {
        if (task.getTaskCode() == null) {
            task.setTaskCode(inspectionTaskService.generateTaskCode());
        }
        inspectionTaskService.save(task);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody InspectionTask task) {
        inspectionTaskService.updateById(task);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        inspectionTaskService.removeById(id);
        return Result.success();
    }
}
