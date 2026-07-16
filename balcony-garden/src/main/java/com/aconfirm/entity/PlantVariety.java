package com.aconfirm.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 植物品种 — 品种库，定义每种植物的养护参数
 */
@Entity
@Table
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlantVariety {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    /** 浇水周期（天） */
    @Column
    private Integer waterCycle;

    /** 施肥周期（天） */
    @Column
    private Integer fertilizerCycle;

    @Column(columnDefinition = "TEXT")
    private String description;
}
