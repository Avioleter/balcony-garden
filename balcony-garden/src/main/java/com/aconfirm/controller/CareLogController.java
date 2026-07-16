package com.aconfirm.controller;

import com.aconfirm.entity.CareLog;
import com.aconfirm.service.CareLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 养护记录 API — 按植物查询 + 新增 / 删除
 */
@RestController
@RequestMapping("/api/care-logs")
public class CareLogController {

    @Autowired
    private CareLogService careLogService;

    @GetMapping
    public List<CareLog> getLogs(@RequestParam(required = false) Long plantId) {
        if (plantId != null) {
            return careLogService.getLogsByPlantId(plantId);
        }
        return careLogService.getAllLogs();
    }

    @PostMapping
    public CareLog create(@RequestBody CareLog careLog) {
        return careLogService.createLog(careLog);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        careLogService.deleteLog(id);
        return "删除成功";
    }
}
