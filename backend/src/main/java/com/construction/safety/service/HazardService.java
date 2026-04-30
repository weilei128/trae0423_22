package com.construction.safety.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.construction.safety.entity.Hazard;

public interface HazardService extends IService<Hazard> {
    
    Page<Hazard> pageWithDetails(Page<Hazard> page, String hazardNo, Integer hazardLevel, Integer status, Long rectifyOwnerId);
    
    String generateHazardNo();
}
