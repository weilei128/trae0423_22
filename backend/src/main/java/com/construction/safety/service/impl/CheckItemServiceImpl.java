package com.construction.safety.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.construction.safety.entity.CheckItem;
import com.construction.safety.entity.InspectionPoint;
import com.construction.safety.mapper.CheckItemMapper;
import com.construction.safety.mapper.InspectionPointMapper;
import com.construction.safety.service.CheckItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CheckItemServiceImpl extends ServiceImpl<CheckItemMapper, CheckItem> implements CheckItemService {

    @Autowired
    private InspectionPointMapper inspectionPointMapper;

    @Override
    public List<CheckItem> getByPointId(Long pointId) {
        LambdaQueryWrapper<CheckItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CheckItem::getPointId, pointId)
                .eq(CheckItem::getStatus, 1)
                .orderByAsc(CheckItem::getSortOrder);
        return this.list(wrapper);
    }

    @Override
    public Page<CheckItem> pageWithPoint(Page<CheckItem> page, Long pointId, String itemName) {
        LambdaQueryWrapper<CheckItem> wrapper = new LambdaQueryWrapper<>();
        if (pointId != null) {
            wrapper.eq(CheckItem::getPointId, pointId);
        }
        if (StringUtils.hasText(itemName)) {
            wrapper.like(CheckItem::getItemName, itemName);
        }
        wrapper.orderByAsc(CheckItem::getSortOrder);
        
        Page<CheckItem> result = this.page(page, wrapper);
        
        if (result.getRecords() != null && !result.getRecords().isEmpty()) {
            List<Long> pointIds = result.getRecords().stream()
                    .map(CheckItem::getPointId)
                    .distinct()
                    .collect(Collectors.toList());
            
            if (!pointIds.isEmpty()) {
                List<InspectionPoint> points = inspectionPointMapper.selectBatchIds(pointIds);
                Map<Long, String> pointMap = points.stream()
                        .collect(Collectors.toMap(InspectionPoint::getId, InspectionPoint::getPointName));
                
                for (CheckItem item : result.getRecords()) {
                    item.setPointName(pointMap.get(item.getPointId()));
                }
            }
        }
        
        return result;
    }
}
