package com.construction.safety.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.construction.safety.entity.Rectification;

public interface RectificationService extends IService<Rectification> {
    
    Page<Rectification> pageByHazardId(Page<Rectification> page, Long hazardId);
}
