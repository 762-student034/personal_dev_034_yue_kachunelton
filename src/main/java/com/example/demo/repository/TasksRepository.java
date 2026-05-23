package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Task;

public interface TasksRepository extends JpaRepository<Task, Integer> {
	List<Task> findByFamilyId(Integer familyId);
	List<Task> findByCategoryId(Integer categoryId);
	List<Task> findByAssignedTo(Integer assignedTo);
	List<Task> findByFamilyIdAndCategoryId(Integer familyId, Integer categoryId);
}