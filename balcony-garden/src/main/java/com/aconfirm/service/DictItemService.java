package com.aconfirm.service;

import com.aconfirm.entity.DictItem;
import com.aconfirm.repository.DictItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class DictItemService {

    @Autowired
    private DictItemRepository dictItemRepository;

    /** 按类型编码获取条目列表（前端下拉框数据源） */
    public List<DictItem> getItemsByTypeCode(String typeCode) {
        return dictItemRepository.findByTypeCode(typeCode);
    }

    /** 按类型编码 + 条目编码精确查找 */
    public Optional<DictItem> getItemByCode(String typeCode, String itemCode) {
        return dictItemRepository.findByTypeCodeAndItemCode(typeCode, itemCode);
    }
}
