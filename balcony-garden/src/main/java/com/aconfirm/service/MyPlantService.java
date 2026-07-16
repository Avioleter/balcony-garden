package com.aconfirm.service;

import com.aconfirm.entity.MyPlant;
import com.aconfirm.repository.MyPlantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class MyPlantService {

    @Autowired
    private MyPlantRepository plantRepository;

    /** 获取所有植物，可选按状态编码筛选 */
    public List<MyPlant> getAllPlants(String status) {
        if (status != null && !status.isEmpty()) {
            return plantRepository.findByStatus_ItemCode(status);
        }
        return plantRepository.findAll();
    }

    public Optional<MyPlant> getPlantById(Long id) {
        return plantRepository.findById(id);
    }

    public List<MyPlant> searchPlants(String name) {
        return plantRepository.findByNameContaining(name);
    }

    public MyPlant createPlant(MyPlant plant) {
        return plantRepository.save(plant);
    }

    public MyPlant updatePlant(Long id, MyPlant plant) {
        plantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("植物不存在: " + id));
        plant.setId(id);
        return plantRepository.save(plant);
    }

    /** 删除植物（关联的养护记录和提醒由数据库 CASCADE 自动清理） */
    public void deletePlant(Long id) {
        plantRepository.deleteById(id);
    }
}
