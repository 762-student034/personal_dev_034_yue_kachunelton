package com.example.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import lombok.Data;

@Data
@Entity
@Table(name = "rewards")
public class Reward {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "family_id", nullable = false)
    private Integer familyId;

    @Column(nullable = false)
    private String name;

    @Column(name = "point_cost", nullable = false)
    private Integer pointCost;

    @Column(nullable = false)
    private String status;
    
    @Column(nullable = false)
    private String availability;
    
    @Column(name="name_hiragana")
    private String nameHiragana;
    
    @Transient
    private String displayName;
    
    @Column(name = "claimed_by")
    private Integer claimedBy;
    
}