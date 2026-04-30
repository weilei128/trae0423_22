package com.construction.safety.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.construction.safety.entity.Worker;

public interface WorkerService extends IService<Worker> {
    
    Page<Worker> pageWithTeam(Page<Worker> page, String name, Long teamId, Integer certificateStatus);
    
    void updateCertificateStatus();
}
