package com.aconfirm.repository;

import com.aconfirm.entity.DictItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface DictItemRepository extends JpaRepository<DictItem, Long> {

    /** 按类型编码查所有条目（如 PLANT_STATUS → 健康/黄叶/枯萎/开花/休眠） */
    List<DictItem> findByTypeCode(String typeCode);

    /** 按类型编码 + 条目编码精确查一条 */
    Optional<DictItem> findByTypeCodeAndItemCode(String typeCode, String itemCode);
}
