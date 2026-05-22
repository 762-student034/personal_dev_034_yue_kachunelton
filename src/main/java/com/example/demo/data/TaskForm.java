package com.example.demo.data;

import java.sql.Date;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Data;

@Data
public class TaskForm {
	
	@NotNull(message= "タスクIDは見つかりませんでした")
	private Integer id;

    @NotBlank(message = "タイトルは必須です")
    private String title;

    @NotNull(message = "カテゴリは必須です")
    private Integer categoryId;

    @NotNull(message = "締め切りは必須です")
    @FutureOrPresent(message = "締め切りは過去に設定できません")
    private Date dueDate;
    
    @NotNull(message="優先度は必須です")
    private Integer pointValue;

    private String description;
}



