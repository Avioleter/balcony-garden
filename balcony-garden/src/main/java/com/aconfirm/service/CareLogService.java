package com.aconfirm.service;

import com.aconfirm.entity.CareLog;
import com.aconfirm.repository.CareLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CareLogService {

    @Autowired
    private CareLogRepository careLogRepository;

    public List<CareLog> getLogsByPlantId(Long plantId) {
        return careLogRepository.findByPlant_IdOrderByCareDateDesc(plantId);
    }

    public List<CareLog> getAllLogs() {
        return careLogRepository.findAll();
    }

    public CareLog createLog(CareLog careLog) {
        return careLogRepository.save(careLog);
    }

    public void deleteLog(Long id) {
        careLogRepository.deleteById(id);
    }
}
