package com.construction.safety.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.construction.safety.common.Result;
import com.construction.safety.entity.SpecialEquipment;
import com.construction.safety.service.SpecialEquipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/special-equipment")
public class SpecialEquipmentController {

    @Autowired
    private SpecialEquipmentService specialEquipmentService;

    @GetMapping("/page")
    public Result<Page<SpecialEquipment>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String equipmentName,
            @RequestParam(required = false) String equipmentType,
            @RequestParam(required = false) Integer certStatus,
            @RequestParam(required = false) Integer status) {
        
        Page<SpecialEquipment> page = new Page<>(current, size);
        Page<SpecialEquipment> result = specialEquipmentService.pageWithDetails(page, equipmentName, equipmentType, certStatus, status);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<SpecialEquipment> getById(@PathVariable Long id) {
        SpecialEquipment equipment = specialEquipmentService.getById(id);
        return Result.success(equipment);
    }

    @PostMapping
    public Result<Void> save(@RequestBody SpecialEquipment equipment) {
        specialEquipmentService.save(equipment);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody SpecialEquipment equipment) {
        specialEquipmentService.updateById(equipment);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        specialEquipmentService.removeById(id);
        return Result.success();
    }

    @PostMapping("/update-cert-status")
    public Result<Void> updateCertStatus() {
        specialEquipmentService.updateCertStatus();
        return Result.success();
    }
}
