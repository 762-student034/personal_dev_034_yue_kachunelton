package com.example.demo.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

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
    private LocalDate dueDate;
    
    private String status;
    
    private String priority;
    
    @Column(name="name_hiragana")
    private String nameHiragana;
    
    @Transient 
    private String displayTitle;
    
	public int getPriorityValue() {
		return switch (this.priority) {
		case "low" -> 1;
		case "medium" -> 2;
		case "high" -> 3;
		default -> 0;
		};
	}

	public int getStatusOrder() {
		return switch (this.status) {
		case "rejected" -> 1;
		case "pending" -> 2;
		case "done" -> 3;
		case "approved" -> 4;
		default -> 99;
		};
	}

}
