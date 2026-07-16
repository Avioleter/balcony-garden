package com.aconfirm.repository;

import com.aconfirm.entity.MyPlant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MyPlantRepository extends JpaRepository<MyPlant, Long> {

    /** 按名称模糊搜索 */
    List<MyPlant> findByNameContaining(String name);

    /** 按状态编码筛选（穿透 DictItem 关联表） */
    List<MyPlant> findByStatus_ItemCode(String itemCode);
}
