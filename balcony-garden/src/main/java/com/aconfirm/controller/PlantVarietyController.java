package com.aconfirm.controller;

import com.aconfirm.entity.PlantVariety;
import com.aconfirm.service.PlantVarietyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 植物品种 API — 完整 CRUD
 */
@RestController
@RequestMapping("/api/varieties")
public class PlantVarietyController {

    @Autowired
    private PlantVarietyService varietyService;

    @GetMapping
    public List<PlantVariety> getAll() {
        return varietyService.getAllVarieties();
    }

    @GetMapping("/{id}")
    public PlantVariety getById(@PathVariable Long id) {
        return varietyService.getVarietyById(id)
                .orElseThrow(() -> new RuntimeException("品种不存在: " + id));
    }

    @GetMapping("/search")
    public List<PlantVariety> search(@RequestParam String name) {
        return varietyService.searchVarieties(name);
    }

    @PostMapping
    public PlantVariety create(@RequestBody PlantVariety variety) {
        return varietyService.createVariety(variety);
    }

    @PutMapping("/{id}")
    public PlantVariety update(@PathVariable Long id, @RequestBody PlantVariety variety) {
        return varietyService.updateVariety(id, variety);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        varietyService.deleteVariety(id);
        return "删除成功";
    }
}
