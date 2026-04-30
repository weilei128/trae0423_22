package com.construction.safety.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.construction.safety.entity.InspectionPoint;
import com.construction.safety.entity.InspectionTask;
import com.construction.safety.entity.SysUser;
import com.construction.safety.entity.Worker;
import com.construction.safety.mapper.InspectionPointMapper;
import com.construction.safety.mapper.InspectionTaskMapper;
import com.construction.safety.mapper.SysUserMapper;
import com.construction.safety.mapper.WorkerMapper;
import com.construction.safety.service.InspectionTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class InspectionTaskServiceImpl extends ServiceImpl<InspectionTaskMapper, InspectionTask> implements InspectionTaskService {

    @Autowired
    private InspectionPointMapper inspectionPointMapper;
    
    @Autowired
    private SysUserMapper sysUserMapper;
    
    @Autowired
    private WorkerMapper workerMapper;

    @Override
    public Page<InspectionTask> pageWithDetails(Page<InspectionTask> page, String taskName, Long pointId, Long inspectorId, Integer status) {
        LambdaQueryWrapper<InspectionTask> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(taskName)) {
            wrapper.like(InspectionTask::getTaskName, taskName);
        }
        if (pointId != null) {
            wrapper.eq(InspectionTask::getPointId, pointId);
        }
        if (inspectorId != null) {
            wrapper.eq(InspectionTask::getInspectorId, inspectorId);
        }
        if (status != null) {
            wrapper.eq(InspectionTask::getStatus, status);
        }
        wrapper.orderByDesc(InspectionTask::getCreateTime);
        
        Page<InspectionTask> result = this.page(page, wrapper);
        
        if (result.getRecords() != null && !result.getRecords().isEmpty()) {
            fillTaskDetails(result.getRecords());
        }
        
        return result;
    }

    @Override
    public String generateTaskCode() {
        String dateStr = DateUtil.format(DateUtil.date(), "yyyyMMdd");
        LambdaQueryWrapper<InspectionTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(InspectionTask::getTaskCode, "IT" + dateStr)
                .orderByDesc(InspectionTask::getTaskCode)
                .last("LIMIT 1");
        InspectionTask lastTask = this.getOne(wrapper);
        
        int seq = 1;
        if (lastTask != null && lastTask.getTaskCode() != null) {
            String code = lastTask.getTaskCode();
            String seqStr = code.substring(code.length() - 4);
            seq = Integer.parseInt(seqStr) + 1;
        }
        
        return "IT" + dateStr + String.format("%04d", seq);
    }

    private void fillTaskDetails(List<InspectionTask> tasks) {
        List<Long> pointIds = tasks.stream()
                .map(InspectionTask::getPointId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        
        List<Long> inspectorIds = tasks.stream()
                .map(InspectionTask::getInspectorId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        
        List<Long> workerIds = tasks.stream()
                .map(InspectionTask::getWorkerId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        
        if (!pointIds.isEmpty()) {
            List<InspectionPoint> points = inspectionPointMapper.selectBatchIds(pointIds);
            Map<Long, String> pointMap = points.stream()
                    .collect(Collectors.toMap(InspectionPoint::getId, InspectionPoint::getPointName));
            for (InspectionTask task : tasks) {
                if (task.getPointId() != null) {
                    task.setPointName(pointMap.get(task.getPointId()));
                }
            }
        }
        
        if (!inspectorIds.isEmpty()) {
            List<SysUser> users = sysUserMapper.selectBatchIds(inspectorIds);
            Map<Long, String> userMap = users.stream()
                    .collect(Collectors.toMap(SysUser::getId, SysUser::getRealName));
            for (InspectionTask task : tasks) {
                if (task.getInspectorId() != null) {
                    task.setInspectorName(userMap.get(task.getInspectorId()));
                }
            }
        }
        
        if (!workerIds.isEmpty()) {
            List<Worker> workers = workerMapper.selectBatchIds(workerIds);
            Map<Long, String> workerMap = workers.stream()
                    .collect(Collectors.toMap(Worker::getId, Worker::getName));
            for (InspectionTask task : tasks) {
                if (task.getWorkerId() != null) {
                    task.setWorkerName(workerMap.get(task.getWorkerId()));
                }
            }
        }
    }
}
