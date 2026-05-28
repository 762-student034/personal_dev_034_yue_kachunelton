package com.example.demo.data;

import java.time.LocalDate;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import org.springframework.format.annotation.DateTimeFormat;

import lombok.Data;

@Data
public class TaskForm {
	
	private Integer id;

    @NotBlank(message = "タイトルは必須です")
    private String title;

    @NotNull(message = "カテゴリは必須です")
    private Integer categoryId;

    @NotNull(message = "締め切りは必須です")
    @FutureOrPresent(message = "締め切りは過去に設定できません")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dueDate;
    
    private Integer pointValue;

    private String description;
    
    @NotNull(message = "担当する子どもを選択してください")
    private Integer assignedTo;
    
    @NotNull(message="優先度は必須です")
    private String priority;
}



