package com.construction.safety.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.construction.safety.entity.Hazard;
import com.construction.safety.entity.InspectionPoint;
import com.construction.safety.entity.SysUser;
import com.construction.safety.mapper.HazardMapper;
import com.construction.safety.mapper.InspectionPointMapper;
import com.construction.safety.mapper.SysUserMapper;
import com.construction.safety.service.HazardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class HazardServiceImpl extends ServiceImpl<HazardMapper, Hazard> implements HazardService {

    @Autowired
    private SysUserMapper sysUserMapper;
    
    @Autowired
    private InspectionPointMapper inspectionPointMapper;

    @Override
    public Page<Hazard> pageWithDetails(Page<Hazard> page, String hazardNo, Integer hazardLevel, Integer status, Long rectifyOwnerId) {
        LambdaQueryWrapper<Hazard> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(hazardNo)) {
            wrapper.like(Hazard::getHazardNo, hazardNo);
        }
        if (hazardLevel != null) {
            wrapper.eq(Hazard::getHazardLevel, hazardLevel);
        }
        if (status != null) {
            wrapper.eq(Hazard::getStatus, status);
        }
        if (rectifyOwnerId != null) {
            wrapper.eq(Hazard::getRectifyOwnerId, rectifyOwnerId);
        }
        wrapper.orderByDesc(Hazard::getCreateTime);
        
        Page<Hazard> result = this.page(page, wrapper);
        
        if (result.getRecords() != null && !result.getRecords().isEmpty()) {
            fillHazardDetails(result.getRecords());
        }
        
        return result;
    }

    @Override
    public String generateHazardNo() {
        String dateStr = DateUtil.format(DateUtil.date(), "yyyyMMdd");
        LambdaQueryWrapper<Hazard> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(Hazard::getHazardNo, "HZ" + dateStr)
                .orderByDesc(Hazard::getHazardNo)
                .last("LIMIT 1");
        Hazard lastHazard = this.getOne(wrapper);
        
        int seq = 1;
        if (lastHazard != null && lastHazard.getHazardNo() != null) {
            String code = lastHazard.getHazardNo();
            String seqStr = code.substring(code.length() - 4);
            seq = Integer.parseInt(seqStr) + 1;
        }
        
        return "HZ" + dateStr + String.format("%04d", seq);
    }

    private void fillHazardDetails(List<Hazard> hazards) {
        List<Long> userIds = hazards.stream()
                .flatMap(h -> {
                    List<Long> ids = new java.util.ArrayList<>();
                    if (h.getReporterId() != null) ids.add(h.getReporterId());
                    if (h.getRectifyOwnerId() != null) ids.add(h.getRectifyOwnerId());
                    return ids.stream();
                })
                .distinct()
                .collect(Collectors.toList());
        
        List<Long> pointIds = hazards.stream()
                .map(Hazard::getPointId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        
        if (!userIds.isEmpty()) {
            List<SysUser> users = sysUserMapper.selectBatchIds(userIds);
            Map<Long, String> userMap = users.stream()
                    .collect(Collectors.toMap(SysUser::getId, SysUser::getRealName));
            for (Hazard hazard : hazards) {
                if (hazard.getReporterId() != null) {
                    hazard.setReporterName(userMap.get(hazard.getReporterId()));
                }
                if (hazard.getRectifyOwnerId() != null) {
                    hazard.setRectifyOwnerName(userMap.get(hazard.getRectifyOwnerId()));
                }
                if (hazard.getHazardLevel() != null) {
                    switch (hazard.getHazardLevel()) {
                        case 1: hazard.setHazardLevelName("一般"); break;
                        case 2: hazard.setHazardLevelName("较大"); break;
                        case 3: hazard.setHazardLevelName("重大"); break;
                    }
                }
            }
        }
        
        if (!pointIds.isEmpty()) {
            List<InspectionPoint> points = inspectionPointMapper.selectBatchIds(pointIds);
            Map<Long, String> pointMap = points.stream()
                    .collect(Collectors.toMap(InspectionPoint::getId, InspectionPoint::getPointName));
            for (Hazard hazard : hazards) {
                if (hazard.getPointId() != null) {
                    hazard.setPointName(pointMap.get(hazard.getPointId()));
                }
            }
        }
    }
}
