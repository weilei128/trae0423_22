package com.construction.safety.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.construction.safety.entity.Team;
import com.construction.safety.entity.Worker;
import com.construction.safety.mapper.TeamMapper;
import com.construction.safety.mapper.WorkerMapper;
import com.construction.safety.service.WorkerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class WorkerServiceImpl extends ServiceImpl<WorkerMapper, Worker> implements WorkerService {

    @Autowired
    private TeamMapper teamMapper;

    @Override
    public Page<Worker> pageWithTeam(Page<Worker> page, String name, Long teamId, Integer certificateStatus) {
        LambdaQueryWrapper<Worker> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(name)) {
            wrapper.like(Worker::getName, name);
        }
        if (teamId != null) {
            wrapper.eq(Worker::getTeamId, teamId);
        }
        if (certificateStatus != null) {
            wrapper.eq(Worker::getCertificateStatus, certificateStatus);
        }
        wrapper.orderByDesc(Worker::getCreateTime);
        
        Page<Worker> result = this.page(page, wrapper);
        
        if (result.getRecords() != null && !result.getRecords().isEmpty()) {
            List<Long> teamIds = result.getRecords().stream()
                    .map(Worker::getTeamId)
                    .filter(id -> id != null)
                    .distinct()
                    .collect(Collectors.toList());
            
            if (!teamIds.isEmpty()) {
                List<Team> teams = teamMapper.selectBatchIds(teamIds);
                Map<Long, String> teamMap = teams.stream()
                        .collect(Collectors.toMap(Team::getId, Team::getTeamName));
                
                for (Worker worker : result.getRecords()) {
                    if (worker.getTeamId() != null) {
                        worker.setTeamName(teamMap.get(worker.getTeamId()));
                    }
                }
            }
        }
        
        return result;
    }

    @Override
    public void updateCertificateStatus() {
        LocalDate today = LocalDate.now();
        LocalDate warningDate = today.plusDays(30);
        
        List<Worker> workers = this.list();
        for (Worker worker : workers) {
            if (worker.getCertificateExpireDate() != null) {
                LocalDate expireDate = worker.getCertificateExpireDate();
                int newStatus;
                
                if (expireDate.isBefore(today)) {
                    newStatus = 2;
                } else if (!expireDate.isAfter(warningDate)) {
                    newStatus = 1;
                } else {
                    newStatus = 0;
                }
                
                if (newStatus != worker.getCertificateStatus()) {
                    worker.setCertificateStatus(newStatus);
                    this.updateById(worker);
                }
            }
        }
    }
}
