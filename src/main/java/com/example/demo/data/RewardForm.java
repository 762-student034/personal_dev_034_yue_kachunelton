package com.example.demo.data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import lombok.Data;

@Data
public class RewardForm {
	
	private Integer id;

    @NotBlank(message = "タイトルは必須です")
    private String name;

    @NotNull(message = "コストは必須です")
    @PositiveOrZero(message="0以上の数字のみです")
    private Integer pointCost;

    private String availability ;
}



