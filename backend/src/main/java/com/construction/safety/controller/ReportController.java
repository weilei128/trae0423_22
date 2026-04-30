package com.construction.safety.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.construction.safety.common.Result;
import com.construction.safety.entity.Hazard;
import com.construction.safety.entity.Team;
import com.construction.safety.entity.Worker;
import com.construction.safety.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api/report")
public class ReportController {

    @Autowired
    private HazardService hazardService;
    
    @Autowired
    private WorkerService workerService;
    
    @Autowired
    private TeamService teamService;
    
    @Autowired
    private RectificationService rectificationService;
    
    @Autowired
    private InspectionTaskService inspectionTaskService;

    @GetMapping("/hazard-trend")
    public Result<List<Map<String, Object>>> getHazardTrend(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        LocalDate start = startDate != null ? LocalDate.parse(startDate) : LocalDate.now().minusMonths(6);
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : LocalDate.now();
        
        List<Map<String, Object>> trend = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
        
        LocalDate current = start.withDayOfMonth(1);
        while (!current.isAfter(end)) {
            String month = current.format(formatter);
            
            LambdaQueryWrapper<Hazard> wrapper = new LambdaQueryWrapper<>();
            wrapper.apply("DATE_FORMAT(create_time, '%Y-%m') = {0}", month);
            long count = hazardService.count(wrapper);
            
            LambdaQueryWrapper<Hazard> rectifiedWrapper = new LambdaQueryWrapper<>();
            rectifiedWrapper.apply("DATE_FORMAT(create_time, '%Y-%m') = {0}", month)
                    .eq(Hazard::getStatus, 4);
            long rectifiedCount = hazardService.count(rectifiedWrapper);
            
            Map<String, Object> data = new HashMap<>();
            data.put("month", month);
            data.put("total", count);
            data.put("rectified", rectifiedCount);
            trend.add(data);
            
            current = current.plusMonths(1);
        }
        
        return Result.success(trend);
    }

    @GetMapping("/hazard-level")
    public Result<Map<String, Object>> getHazardLevelStats() {
        Map<String, Object> result = new HashMap<>();
        
        LambdaQueryWrapper<Hazard> level1Wrapper = new LambdaQueryWrapper<>();
        level1Wrapper.eq(Hazard::getHazardLevel, 1);
        long level1Count = hazardService.count(level1Wrapper);
        
        LambdaQueryWrapper<Hazard> level2Wrapper = new LambdaQueryWrapper<>();
        level2Wrapper.eq(Hazard::getHazardLevel, 2);
        long level2Count = hazardService.count(level2Wrapper);
        
        LambdaQueryWrapper<Hazard> level3Wrapper = new LambdaQueryWrapper<>();
        level3Wrapper.eq(Hazard::getHazardLevel, 3);
        long level3Count = hazardService.count(level3Wrapper);
        
        result.put("level1", level1Count);
        result.put("level2", level2Count);
        result.put("level3", level3Count);
        
        return Result.success(result);
    }

    @GetMapping("/rectification-rate")
    public Result<Map<String, Object>> getRectificationRate() {
        Map<String, Object> result = new HashMap<>();
        
        long total = hazardService.count();
        
        LambdaQueryWrapper<Hazard> rectifiedWrapper = new LambdaQueryWrapper<>();
        rectifiedWrapper.eq(Hazard::getStatus, 4);
        long rectified = hazardService.count(rectifiedWrapper);
        
        double rate = total > 0 ? (double) rectified / total * 100 : 0;
        
        result.put("total", total);
        result.put("rectified", rectified);
        result.put("rate", Math.round(rate * 100.0) / 100.0);
        
        return Result.success(result);
    }

    @GetMapping("/team-safety-score")
    public Result<List<Map<String, Object>>> getTeamSafetyScore() {
        List<Map<String, Object>> result = new ArrayList<>();
        
        List<Team> teams = teamService.list();
        
        for (Team team : teams) {
            LambdaQueryWrapper<Worker> workerWrapper = new LambdaQueryWrapper<>();
            workerWrapper.eq(Worker::getTeamId, team.getId());
            long workerCount = workerService.count(workerWrapper);
            
            int score = 100;
            
            Map<String, Object> item = new HashMap<>();
            item.put("teamId", team.getId());
            item.put("teamName", team.getTeamName());
            item.put("workerCount", workerCount);
            item.put("score", score);
            result.add(item);
        }
        
        return Result.success(result);
    }

    @GetMapping("/dashboard-stats")
    public Result<Map<String, Object>> getDashboardStats() {
        Map<String, Object> result = new HashMap<>();
        
        long workerCount = workerService.count();
        long teamCount = teamService.count();
        long hazardCount = hazardService.count();
        
        LambdaQueryWrapper<Hazard> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.in(Hazard::getStatus, 0, 1, 2, 3);
        long pendingHazardCount = hazardService.count(pendingWrapper);
        
        LambdaQueryWrapper<Hazard> highLevelWrapper = new LambdaQueryWrapper<>();
        highLevelWrapper.eq(Hazard::getHazardLevel, 3)
                .in(Hazard::getStatus, 0, 1, 2);
        long highLevelHazardCount = hazardService.count(highLevelWrapper);
        
        result.put("workerCount", workerCount);
        result.put("teamCount", teamCount);
        result.put("hazardCount", hazardCount);
        result.put("pendingHazardCount", pendingHazardCount);
        result.put("highLevelHazardCount", highLevelHazardCount);
        
        return Result.success(result);
    }
}
