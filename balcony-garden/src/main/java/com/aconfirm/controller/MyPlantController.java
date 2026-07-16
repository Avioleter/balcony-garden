package com.aconfirm.controller;

import com.aconfirm.entity.MyPlant;
import com.aconfirm.service.MyPlantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 我的植物 API — CRUD + 按状态筛选 + 搜索
 */
@RestController
@RequestMapping("/api/plants")
public class MyPlantController {

    @Autowired
    private MyPlantService plantService;

    @GetMapping
    public List<MyPlant> getAll(@RequestParam(required = false) String status) {
        return plantService.getAllPlants(status);
    }

    @GetMapping("/{id}")
    public MyPlant getById(@PathVariable Long id) {
        return plantService.getPlantById(id)
                .orElseThrow(() -> new RuntimeException("植物不存在: " + id));
    }

    @GetMapping("/search")
    public List<MyPlant> search(@RequestParam String name) {
        return plantService.searchPlants(name);
    }

    @PostMapping
    public MyPlant create(@RequestBody MyPlant plant) {
        return plantService.createPlant(plant);
    }

    @PutMapping("/{id}")
    public MyPlant update(@PathVariable Long id, @RequestBody MyPlant plant) {
        return plantService.updatePlant(id, plant);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        plantService.deletePlant(id);
        return "删除成功";
    }
}
