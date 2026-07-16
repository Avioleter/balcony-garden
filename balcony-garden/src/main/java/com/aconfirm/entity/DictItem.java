package com.aconfirm.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 数据字典条目 — 统一管理下拉框选项（植物状态 / 养护类型）
 */
@Entity
@Table
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DictItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 字典类型编码：PLANT_STATUS 或 CARE_TYPE */
    @Column(nullable = false, length = 50)
    private String typeCode;

    /** 条目编码：HEALTHY / WATERING 等 */
    @Column(nullable = false, length = 50)
    private String itemCode;

    /** 条目显示名称：健康 / 浇水 等 */
    @Column(nullable = false, length = 100)
    private String itemName;

    /** 排序号，越小越靠前 */
    @Column(name = "sort_order")
    private Integer sortOrder;
}
