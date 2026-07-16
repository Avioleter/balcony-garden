package com.aconfirm.repository;

import com.aconfirm.entity.PlantVariety;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PlantVarietyRepository extends JpaRepository<PlantVariety, Long> {

    /** 按名称模糊搜索 */
    List<PlantVariety> findByNameContaining(String name);
}
