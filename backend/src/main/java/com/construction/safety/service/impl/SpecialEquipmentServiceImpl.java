package com.construction.safety.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.construction.safety.entity.SpecialEquipment;
import com.construction.safety.mapper.SpecialEquipmentMapper;
import com.construction.safety.service.SpecialEquipmentService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.time.LocalDate;
import java.util.List;

@Service
public class SpecialEquipmentServiceImpl extends ServiceImpl<SpecialEquipmentMapper, SpecialEquipment> implements SpecialEquipmentService {

    @Override
    public Page<SpecialEquipment> pageWithDetails(Page<SpecialEquipment> page, String equipmentName, String equipmentType, Integer certStatus, Integer status) {
        LambdaQueryWrapper<SpecialEquipment> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(equipmentName)) {
            wrapper.like(SpecialEquipment::getEquipmentName, equipmentName);
        }
        if (StringUtils.hasText(equipmentType)) {
            wrapper.eq(SpecialEquipment::getEquipmentType, equipmentType);
        }
        if (certStatus != null) {
            wrapper.eq(SpecialEquipment::getCertStatus, certStatus);
        }
        if (status != null) {
            wrapper.eq(SpecialEquipment::getStatus, status);
        }
        wrapper.orderByDesc(SpecialEquipment::getCreateTime);
        
        return this.page(page, wrapper);
    }

    @Override
    public void updateCertStatus() {
        LocalDate today = LocalDate.now();
        LocalDate warningDate = today.plusDays(30);
        
        List<SpecialEquipment> equipments = this.list();
        for (SpecialEquipment equipment : equipments) {
            if (equipment.getInspectionValidDate() != null) {
                LocalDate expireDate = equipment.getInspectionValidDate();
                int newStatus;
                
                if (expireDate.isBefore(today)) {
                    newStatus = 2;
                } else if (!expireDate.isAfter(warningDate)) {
                    newStatus = 1;
                } else {
                    newStatus = 0;
                }
                
                if (newStatus != equipment.getCertStatus()) {
                    equipment.setCertStatus(newStatus);
                    this.updateById(equipment);
                }
            }
        }
    }
}
