package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.demo.entity.Task;

public interface TasksRepository extends JpaRepository<Task, Integer> {

	List<Task> findByFamilyId(Integer familyId);
	List<Task> findByCategoryId(Integer categoryId);
	List<Task> findByAssignedTo(Integer assignedTo);
	List<Task> findByAssignedToAndStatusIn(Integer assignedTo, List<String> statuses);
	List<Task> findByFamilyIdAndCategoryId(Integer familyId, Integer categoryId);
	List<Task> findByStatusAndFamilyId(String status, Integer familyId);
	List<Task> findByStatusAndFamilyIdAndCategoryId(String status, Integer familyId,  Integer categoryId);

	@Query("""
		    SELECT t FROM Task t
		    WHERE t.familyId = :familyId
		      AND t.categoryId = :categoryId
		    ORDER BY 
		        CASE t.status
		            WHEN 'rejected' THEN 1
		            WHEN 'pending' THEN 2
		            WHEN 'done' THEN 3
		            WHEN 'approved' THEN 4
		            ELSE 99
		        END,
		        t.pointValue DESC,
		        t.dueDate ASC,
		        t.id ASC
		""")
		List<Task> findSortedByCategory(Integer familyId, Integer categoryId);

	@Query("""
		    SELECT t FROM Task t
		    WHERE t.familyId = :familyId
		    ORDER BY 
		        CASE t.status
		            WHEN 'rejected' THEN 1
		            WHEN 'pending' THEN 2
		            WHEN 'done' THEN 3
		            WHEN 'approved' THEN 4
		            ELSE 99
		        END,
		        t.pointValue DESC,
		        t.dueDate ASC,
		        t.id ASC
		""")
		List<Task> findSorted(Integer familyId);
	
	@Query("""
		    SELECT t FROM Task t
		    WHERE t.familyId = :familyId AND t.status = 'done'
		    ORDER BY t.pointValue DESC, t.dueDate ASC, t.id ASC
		""")
		List<Task> findSortedFinished(Integer familyId);
	
	@Query("""
		    SELECT t FROM Task t
		    WHERE t.familyId = :familyId AND t.status = 'pending'
		    ORDER BY t.pointValue DESC, t.dueDate ASC, t.id ASC
		""")
		List<Task> findSortedUnfinished(Integer familyId);

	@Query("""
		    SELECT t FROM Task t
		    WHERE t.familyId = :familyId AND t.status = 'pending' AND t.dueDate < CURRENT_DATE
		    ORDER BY t.pointValue DESC, t.dueDate ASC, t.id ASC
		""")
		List<Task> findSortedUnfinishedAndOverdue(Integer familyId);


	
}