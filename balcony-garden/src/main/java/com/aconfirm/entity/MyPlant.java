package com.aconfirm.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;

/**
 * 我的植物 — 核心模型，关联品种和状态
 */
@Entity
@Table
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MyPlant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    /** 所属品种 */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "variety_id")
    private PlantVariety variety;

    /** 当前状态（引用数据字典 PLANT_STATUS） */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "status_id")
    private DictItem status;

    @Column
    private LocalDate plantDate;

    @Column(length = 100)
    private String location;

    @Column(columnDefinition = "TEXT")
    private String remark;
}
