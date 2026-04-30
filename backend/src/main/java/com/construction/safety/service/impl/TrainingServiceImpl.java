package com.construction.safety.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.construction.safety.entity.Training;
import com.construction.safety.mapper.TrainingMapper;
import com.construction.safety.service.TrainingService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class TrainingServiceImpl extends ServiceImpl<TrainingMapper, Training> implements TrainingService {

    @Override
    public Page<Training> pageWithDetails(Page<Training> page, String trainingName, String trainingType, Integer status) {
        LambdaQueryWrapper<Training> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(trainingName)) {
            wrapper.like(Training::getTrainingName, trainingName);
        }
        if (StringUtils.hasText(trainingType)) {
            wrapper.eq(Training::getTrainingType, trainingType);
        }
        if (status != null) {
            wrapper.eq(Training::getStatus, status);
        }
        wrapper.orderByDesc(Training::getCreateTime);
        
        return this.page(page, wrapper);
    }
}
