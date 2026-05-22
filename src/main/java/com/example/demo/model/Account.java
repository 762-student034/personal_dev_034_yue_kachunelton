package com.example.demo.model;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import lombok.Data;

@Component
@SessionScope
@Data
public class Account {

	private String name;
	private Integer id;
	private String familyId;
	private String role;
	private Integer totalPoints;
}
