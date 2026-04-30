package com.construction.safety.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.construction.safety.entity.TrainingWorker;

public interface TrainingWorkerService extends IService<TrainingWorker> {
    
    Page<TrainingWorker> pageByTrainingId(Page<TrainingWorker> page, Long trainingId);
    
    Page<TrainingWorker> pageByWorkerId(Page<TrainingWorker> page, Long workerId);
}
