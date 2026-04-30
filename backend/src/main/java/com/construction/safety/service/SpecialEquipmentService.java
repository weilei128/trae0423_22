package com.construction.safety.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.construction.safety.entity.SpecialEquipment;

public interface SpecialEquipmentService extends IService<SpecialEquipment> {
    
    Page<SpecialEquipment> pageWithDetails(Page<SpecialEquipment> page, String equipmentName, String equipmentType, Integer certStatus, Integer status);
    
    void updateCertStatus();
}
