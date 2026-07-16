package com.aconfirm.controller;

import com.aconfirm.entity.DictItem;
import com.aconfirm.service.DictItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 数据字典 API — 为前端下拉框提供选项数据
 */
@RestController
@RequestMapping("/api/dict")
public class DictItemController {

    @Autowired
    private DictItemService dictItemService;

    /** GET /api/dict/items?typeCode=PLANT_STATUS */
    @GetMapping("/items")
    public List<DictItem> getItems(@RequestParam String typeCode) {
        return dictItemService.getItemsByTypeCode(typeCode);
    }
}
