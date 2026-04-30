package com.construction.safety.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.construction.safety.entity.Training;

public interface TrainingService extends IService<Training> {
    
    Page<Training> pageWithDetails(Page<Training> page, String trainingName, String trainingType, Integer status);
}
