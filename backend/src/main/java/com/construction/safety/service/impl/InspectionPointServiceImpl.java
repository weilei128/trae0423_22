package com.construction.safety.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.construction.safety.entity.InspectionPoint;
import com.construction.safety.mapper.InspectionPointMapper;
import com.construction.safety.service.InspectionPointService;
import org.springframework.stereotype.Service;

@Service
public class InspectionPointServiceImpl extends ServiceImpl<InspectionPointMapper, InspectionPoint> implements InspectionPointService {
}
