package com.aconfirm.service;

import com.aconfirm.entity.PlantVariety;
import com.aconfirm.repository.PlantVarietyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class PlantVarietyService {

    @Autowired
    private PlantVarietyRepository varietyRepository;

    public List<PlantVariety> getAllVarieties() {
        return varietyRepository.findAll();
    }

    public Optional<PlantVariety> getVarietyById(Long id) {
        return varietyRepository.findById(id);
    }

    public List<PlantVariety> searchVarieties(String name) {
        return varietyRepository.findByNameContaining(name);
    }

    public PlantVariety createVariety(PlantVariety variety) {
        return varietyRepository.save(variety);
    }

    public PlantVariety updateVariety(Long id, PlantVariety variety) {
        varietyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("品种不存在: " + id));
        variety.setId(id);
        return varietyRepository.save(variety);
    }

    public void deleteVariety(Long id) {
        varietyRepository.deleteById(id);
    }
}
