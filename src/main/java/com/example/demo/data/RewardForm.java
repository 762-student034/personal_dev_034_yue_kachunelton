package com.example.demo.data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Data;

@Data
public class RewardForm {
	
	private Integer id;

    @NotBlank(message = "タイトルは必須です")
    private String name;

    @NotNull(message = "コストは必須です")
    private Integer pointCost;

    @NotNull(message = "状態は必須です")
    private String status;
    

    
    private String availability ;
}



