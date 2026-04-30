package com.construction.safety.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.construction.safety.entity.CheckItem;
import java.util.List;

public interface CheckItemService extends IService<CheckItem> {
    
    List<CheckItem> getByPointId(Long pointId);
    
    Page<CheckItem> pageWithPoint(Page<CheckItem> page, Long pointId, String itemName);
}
