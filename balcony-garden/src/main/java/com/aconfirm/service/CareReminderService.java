package com.aconfirm.service;

import com.aconfirm.entity.CareLog;
import com.aconfirm.entity.CareReminder;
import com.aconfirm.entity.DictItem;
import com.aconfirm.entity.MyPlant;
import com.aconfirm.repository.CareLogRepository;
import com.aconfirm.repository.CareReminderRepository;
import com.aconfirm.repository.DictItemRepository;
import com.aconfirm.repository.MyPlantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CareReminderService {

    @Autowired
    private CareReminderRepository reminderRepository;

    @Autowired
    private MyPlantRepository plantRepository;

    @Autowired
    private DictItemRepository dictItemRepository;

    @Autowired
    private CareLogRepository careLogRepository;

    public List<CareReminder> getPendingReminders() {
        return reminderRepository.findByIsCompletedFalse();
    }

    public List<CareReminder> getAllReminders() {
        return reminderRepository.findAll();
    }

    public List<CareReminder> getRemindersByPlantId(Long plantId) {
        return reminderRepository.findByPlant_IdOrderByNextDateAsc(plantId);
    }

    public CareReminder createReminder(CareReminder reminder) {
        MyPlant plant = plantRepository.findById(reminder.getPlant().getId())
                .orElseThrow(() -> new RuntimeException("植物不存在: " + reminder.getPlant().getId()));
        DictItem type = dictItemRepository.findById(reminder.getReminderType().getId())
                .orElseThrow(() -> new RuntimeException("提醒类型不存在: " + reminder.getReminderType().getId()));
        reminder.setPlant(plant);
        reminder.setReminderType(type);
        reminder.setIsCompleted(false);
        return reminderRepository.save(reminder);
    }

    /** 标记完成，同时自动生成养护记录 */
    public CareReminder completeReminder(Long id) {
        CareReminder reminder = reminderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("提醒不存在: " + id));
        reminder.setIsCompleted(true);
        CareReminder saved = reminderRepository.save(reminder);

        CareLog log = new CareLog();
        log.setPlant(saved.getPlant());
        log.setCareType(saved.getReminderType());
        log.setCareDate(LocalDateTime.now());
        log.setDetail("根据提醒自动记录 · " + saved.getReminderType().getItemName());
        careLogRepository.save(log);

        return saved;
    }

    public void deleteReminder(Long id) {
        reminderRepository.deleteById(id);
    }
}
