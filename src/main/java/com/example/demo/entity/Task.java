package com.example.demo.entity;

import java.sql.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Data;

@Entity
@Data
@Table(name = "tasks")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "family_id")
    private Integer familyId;
    
    @Column(name = "category_id")
    private Integer categoryId;

    @Column(name = "assigned_to")
    private Integer assignedTo;

    @Column(name="created_by")
    private Integer createdBy;
    
    private String title;

    private String description;

    @Column(name = "point_value")
    private Integer pointValue;
    
    @Column(name="due_date")
    private Date dueDate;
    
    private String status;
    
    private String priority;
    

    

}
