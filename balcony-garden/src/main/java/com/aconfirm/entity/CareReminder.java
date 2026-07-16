package com.aconfirm.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;

/**
 * 养护提醒 — 植物养护的 TODO 列表
 */
@Entity
@Table
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CareReminder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "plant_id", nullable = false)
    private MyPlant plant;

    /** 提醒类型（引用数据字典 CARE_TYPE） */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "reminder_type_id")
    private DictItem reminderType;

    @Column(name = "next_date", nullable = false)
    private LocalDate nextDate;

    /** 是否已完成，默认 false */
    @Column(name = "is_completed", nullable = false)
    private Boolean isCompleted = false;

    @Column(length = 255)
    private String remark;
}
