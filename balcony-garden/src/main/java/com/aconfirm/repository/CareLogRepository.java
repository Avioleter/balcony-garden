package com.aconfirm.repository;

import com.aconfirm.entity.CareLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CareLogRepository extends JpaRepository<CareLog, Long> {

    /** 按植物 ID 查养护记录，时间倒序 */
    List<CareLog> findByPlant_IdOrderByCareDateDesc(Long plantId);
}
