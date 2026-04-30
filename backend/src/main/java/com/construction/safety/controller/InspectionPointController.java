package com.construction.safety.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.construction.safety.common.Result;
import com.construction.safety.entity.InspectionPoint;
import com.construction.safety.service.InspectionPointService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/inspection-point")
public class InspectionPointController {

    @Autowired
    private InspectionPointService inspectionPointService;

    @GetMapping("/page")
    public Result<Page<InspectionPoint>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String pointName,
            @RequestParam(required = false) String pointCode,
            @RequestParam(required = false) Integer status) {
        
        Page<InspectionPoint> page = new Page<>(current, size);
        LambdaQueryWrapper<InspectionPoint> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(pointName)) {
            wrapper.like(InspectionPoint::getPointName, pointName);
        }
        if (StringUtils.hasText(pointCode)) {
            wrapper.like(InspectionPoint::getPointCode, pointCode);
        }
        if (status != null) {
            wrapper.eq(InspectionPoint::getStatus, status);
        }
        wrapper.orderByDesc(InspectionPoint::getCreateTime);
        
        Page<InspectionPoint> result = inspectionPointService.page(page, wrapper);
        return Result.success(result);
    }

    @GetMapping("/list")
    public Result<List<InspectionPoint>> list() {
        LambdaQueryWrapper<InspectionPoint> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InspectionPoint::getStatus, 1).orderByAsc(InspectionPoint::getPointName);
        List<InspectionPoint> list = inspectionPointService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<InspectionPoint> getById(@PathVariable Long id) {
        InspectionPoint point = inspectionPointService.getById(id);
        return Result.success(point);
    }

    @PostMapping
    public Result<Void> save(@RequestBody InspectionPoint point) {
        inspectionPointService.save(point);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody InspectionPoint point) {
        inspectionPointService.updateById(point);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        inspectionPointService.removeById(id);
        return Result.success();
    }
}
