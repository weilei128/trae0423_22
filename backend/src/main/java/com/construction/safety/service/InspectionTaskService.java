package com.construction.safety.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.construction.safety.entity.InspectionTask;

public interface InspectionTaskService extends IService<InspectionTask> {
    
    Page<InspectionTask> pageWithDetails(Page<InspectionTask> page, String taskName, Long pointId, Long inspectorId, Integer status);
    
    String generateTaskCode();
}
