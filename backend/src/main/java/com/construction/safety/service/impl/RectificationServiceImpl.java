package com.construction.safety.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.construction.safety.entity.Hazard;
import com.construction.safety.entity.Rectification;
import com.construction.safety.entity.SysUser;
import com.construction.safety.mapper.HazardMapper;
import com.construction.safety.mapper.RectificationMapper;
import com.construction.safety.mapper.SysUserMapper;
import com.construction.safety.service.RectificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RectificationServiceImpl extends ServiceImpl<RectificationMapper, Rectification> implements RectificationService {

    @Autowired
    private SysUserMapper sysUserMapper;
    
    @Autowired
    private HazardMapper hazardMapper;

    @Override
    public Page<Rectification> pageByHazardId(Page<Rectification> page, Long hazardId) {
        LambdaQueryWrapper<Rectification> wrapper = new LambdaQueryWrapper<>();
        if (hazardId != null) {
            wrapper.eq(Rectification::getHazardId, hazardId);
        }
        wrapper.orderByDesc(Rectification::getCreateTime);
        
        Page<Rectification> result = this.page(page, wrapper);
        
        if (result.getRecords() != null && !result.getRecords().isEmpty()) {
            fillRectificationDetails(result.getRecords());
        }
        
        return result;
    }

    private void fillRectificationDetails(List<Rectification> rectifications) {
        List<Long> userIds = rectifications.stream()
                .flatMap(r -> {
                    List<Long> ids = new java.util.ArrayList<>();
                    if (r.getRectifierId() != null) ids.add(r.getRectifierId());
                    if (r.getReviewerId() != null) ids.add(r.getReviewerId());
                    return ids.stream();
                })
                .distinct()
                .collect(Collectors.toList());
        
        List<Long> hazardIds = rectifications.stream()
                .map(Rectification::getHazardId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        
        if (!userIds.isEmpty()) {
            List<SysUser> users = sysUserMapper.selectBatchIds(userIds);
            Map<Long, String> userMap = users.stream()
                    .collect(Collectors.toMap(SysUser::getId, SysUser::getRealName));
            for (Rectification rectification : rectifications) {
                if (rectification.getRectifierId() != null) {
                    rectification.setRectifierName(userMap.get(rectification.getRectifierId()));
                }
                if (rectification.getReviewerId() != null) {
                    rectification.setReviewerName(userMap.get(rectification.getReviewerId()));
                }
            }
        }
        
        if (!hazardIds.isEmpty()) {
            List<Hazard> hazards = hazardMapper.selectBatchIds(hazardIds);
            Map<Long, String> hazardMap = hazards.stream()
                    .collect(Collectors.toMap(Hazard::getId, Hazard::getDescription));
            for (Rectification rectification : rectifications) {
                if (rectification.getHazardId() != null) {
                    rectification.setHazardDescription(hazardMap.get(rectification.getHazardId()));
                }
            }
        }
    }
}
