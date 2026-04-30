package com.construction.safety.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.construction.safety.entity.Team;
import com.construction.safety.entity.Training;
import com.construction.safety.entity.TrainingWorker;
import com.construction.safety.entity.Worker;
import com.construction.safety.mapper.TeamMapper;
import com.construction.safety.mapper.TrainingMapper;
import com.construction.safety.mapper.TrainingWorkerMapper;
import com.construction.safety.mapper.WorkerMapper;
import com.construction.safety.service.TrainingWorkerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TrainingWorkerServiceImpl extends ServiceImpl<TrainingWorkerMapper, TrainingWorker> implements TrainingWorkerService {

    @Autowired
    private WorkerMapper workerMapper;
    
    @Autowired
    private TrainingMapper trainingMapper;
    
    @Autowired
    private TeamMapper teamMapper;

    @Override
    public Page<TrainingWorker> pageByTrainingId(Page<TrainingWorker> page, Long trainingId) {
        LambdaQueryWrapper<TrainingWorker> wrapper = new LambdaQueryWrapper<>();
        if (trainingId != null) {
            wrapper.eq(TrainingWorker::getTrainingId, trainingId);
        }
        wrapper.orderByDesc(TrainingWorker::getCreateTime);
        
        Page<TrainingWorker> result = this.page(page, wrapper);
        fillDetails(result.getRecords());
        return result;
    }

    @Override
    public Page<TrainingWorker> pageByWorkerId(Page<TrainingWorker> page, Long workerId) {
        LambdaQueryWrapper<TrainingWorker> wrapper = new LambdaQueryWrapper<>();
        if (workerId != null) {
            wrapper.eq(TrainingWorker::getWorkerId, workerId);
        }
        wrapper.orderByDesc(TrainingWorker::getCreateTime);
        
        Page<TrainingWorker> result = this.page(page, wrapper);
        fillDetails(result.getRecords());
        return result;
    }

    private void fillDetails(List<TrainingWorker> records) {
        if (records == null || records.isEmpty()) {
            return;
        }
        
        List<Long> workerIds = records.stream()
                .map(TrainingWorker::getWorkerId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        
        List<Long> trainingIds = records.stream()
                .map(TrainingWorker::getTrainingId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        
        if (!workerIds.isEmpty()) {
            List<Worker> workers = workerMapper.selectBatchIds(workerIds);
            Map<Long, Worker> workerMap = workers.stream()
                    .collect(Collectors.toMap(Worker::getId, w -> w));
            
            List<Long> teamIds = workers.stream()
                    .map(Worker::getTeamId)
                    .filter(id -> id != null)
                    .distinct()
                    .collect(Collectors.toList());
            
            Map<Long, String> teamMap = null;
            if (!teamIds.isEmpty()) {
                List<Team> teams = teamMapper.selectBatchIds(teamIds);
                teamMap = teams.stream()
                        .collect(Collectors.toMap(Team::getId, Team::getTeamName));
            }
            
            for (TrainingWorker tw : records) {
                Worker worker = workerMap.get(tw.getWorkerId());
                if (worker != null) {
                    tw.setWorkerName(worker.getName());
                    tw.setWorkType(worker.getWorkType());
                    if (teamMap != null && worker.getTeamId() != null) {
                        tw.setTeamName(teamMap.get(worker.getTeamId()));
                    }
                }
            }
        }
        
        if (!trainingIds.isEmpty()) {
            List<Training> trainings = trainingMapper.selectBatchIds(trainingIds);
            Map<Long, String> trainingMap = trainings.stream()
                    .collect(Collectors.toMap(Training::getId, Training::getTrainingName));
            
            for (TrainingWorker tw : records) {
                tw.setTrainingName(trainingMap.get(tw.getTrainingId()));
            }
        }
    }
}
