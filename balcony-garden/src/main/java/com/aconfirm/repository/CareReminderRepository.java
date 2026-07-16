package com.aconfirm.repository;

import com.aconfirm.entity.CareReminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CareReminderRepository extends JpaRepository<CareReminder, Long> {

    /** 按植物 ID 查提醒，日期升序 */
    List<CareReminder> findByPlant_IdOrderByNextDateAsc(Long plantId);

    /** 查所有未完成的提醒 */
    List<CareReminder> findByIsCompletedFalse();
}
