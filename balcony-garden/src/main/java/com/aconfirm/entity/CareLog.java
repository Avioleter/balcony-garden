package com.aconfirm.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

/**
 * 养护记录 — 主子关系的子方，一株植物可有多条养护记录
 */
@Entity
@Table
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CareLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 关联植物（外键 → my_plant.id，级联删除） */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "plant_id", nullable = false)
    private MyPlant plant;

    /** 养护类型（引用数据字典 CARE_TYPE） */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "care_type_id")
    private DictItem careType;

    @Column(name = "care_date", nullable = false)
    private LocalDateTime careDate;

    @Column(columnDefinition = "TEXT")
    private String detail;
}
