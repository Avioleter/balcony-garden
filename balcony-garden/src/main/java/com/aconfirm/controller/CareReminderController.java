package com.aconfirm.controller;

import com.aconfirm.entity.CareReminder;
import com.aconfirm.service.CareReminderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 养护提醒 API — 待办列表 + 标记完成 + CRUD
 */
@RestController
@RequestMapping("/api/reminders")
public class CareReminderController {

    @Autowired
    private CareReminderService reminderService;

    @GetMapping
    public List<CareReminder> getReminders(
            @RequestParam(required = false) Long plantId,
            @RequestParam(required = false, defaultValue = "false") boolean showAll) {
        if (plantId != null) {
            return reminderService.getRemindersByPlantId(plantId);
        }
        return showAll ? reminderService.getAllReminders() : reminderService.getPendingReminders();
    }

    @PostMapping
    public CareReminder create(@RequestBody CareReminder reminder) {
        return reminderService.createReminder(reminder);
    }

    /** 标记完成，自动生成养护记录 */
    @PutMapping("/{id}/complete")
    public CareReminder complete(@PathVariable Long id) {
        return reminderService.completeReminder(id);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        reminderService.deleteReminder(id);
        return "删除成功";
    }
}
