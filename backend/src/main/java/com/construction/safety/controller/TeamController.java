package com.construction.safety.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.construction.safety.common.Result;
import com.construction.safety.entity.Team;
import com.construction.safety.service.TeamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/team")
public class TeamController {

    @Autowired
    private TeamService teamService;

    @GetMapping("/page")
    public Result<Page<Team>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String teamName,
            @RequestParam(required = false) Integer status) {
        
        Page<Team> page = new Page<>(current, size);
        LambdaQueryWrapper<Team> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(teamName)) {
            wrapper.like(Team::getTeamName, teamName);
        }
        if (status != null) {
            wrapper.eq(Team::getStatus, status);
        }
        wrapper.orderByDesc(Team::getCreateTime);
        
        Page<Team> result = teamService.page(page, wrapper);
        return Result.success(result);
    }

    @GetMapping("/list")
    public Result<List<Team>> list() {
        LambdaQueryWrapper<Team> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Team::getStatus, 1).orderByAsc(Team::getTeamName);
        List<Team> list = teamService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Team> getById(@PathVariable Long id) {
        Team team = teamService.getById(id);
        return Result.success(team);
    }

    @PostMapping
    public Result<Void> save(@RequestBody Team team) {
        teamService.save(team);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Team team) {
        teamService.updateById(team);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        teamService.removeById(id);
        return Result.success();
    }
}
