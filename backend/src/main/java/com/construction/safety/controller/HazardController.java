package com.construction.safety.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.construction.safety.common.Result;
import com.construction.safety.entity.Hazard;
import com.construction.safety.service.HazardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/hazard")
public class HazardController {

    @Autowired
    private HazardService hazardService;

    @GetMapping("/page")
    public Result<Page<Hazard>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String hazardNo,
            @RequestParam(required = false) Integer hazardLevel,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long rectifyOwnerId) {
        
        Page<Hazard> page = new Page<>(current, size);
        Page<Hazard> result = hazardService.pageWithDetails(page, hazardNo, hazardLevel, status, rectifyOwnerId);
        return Result.success(result);
    }

    @GetMapping("/list")
    public Result<List<Hazard>> list() {
        LambdaQueryWrapper<Hazard> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Hazard::getCreateTime);
        List<Hazard> list = hazardService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/code")
    public Result<Map<String, String>> generateCode() {
        String code = hazardService.generateHazardNo();
        Map<String, String> result = new HashMap<>();
        result.put("hazardNo", code);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Hazard> getById(@PathVariable Long id) {
        Hazard hazard = hazardService.getById(id);
        return Result.success(hazard);
    }

    @PostMapping
    public Result<Void> save(@RequestBody Hazard hazard) {
        if (hazard.getHazardNo() == null) {
            hazard.setHazardNo(hazardService.generateHazardNo());
        }
        hazardService.save(hazard);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Hazard hazard) {
        hazardService.updateById(hazard);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        hazardService.removeById(id);
        return Result.success();
    }
}
