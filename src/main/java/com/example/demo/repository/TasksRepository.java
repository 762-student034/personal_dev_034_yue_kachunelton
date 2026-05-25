package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Task;

public interface TasksRepository extends JpaRepository<Task, Integer> {
	List<Task> findByFamilyId(Integer familyId);
	List<Task> findByCategoryId(Integer categoryId);
	List<Task> findByAssignedToAndStatusIn(Integer assignedTo, List<String> statuses);
	List<Task> findByFamilyIdAndCategoryId(Integer familyId, Integer categoryId);
	List<Task> findByStatusAndFamilyId(String status, Integer familyId);
	List<Task> findByStatusAndFamilyIdAndCategoryId(String status, Integer familyId,  Integer categoryId);

	
}