package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.entity.Task;

public interface TasksRepository extends JpaRepository<Task, Integer> {

	List<Task> findByFamilyId(Integer familyId);

	List<Task> findByCategoryId(Integer categoryId);

	List<Task> findByAssignedTo(Integer assignedTo);

	List<Task> findByAssignedToAndStatusIn(Integer assignedTo, List<String> statuses);

	List<Task> findByFamilyIdAndCategoryId(Integer familyId, Integer categoryId);

	List<Task> findByStatusAndFamilyId(String status, Integer familyId);

	List<Task> findByStatusAndFamilyIdAndCategoryId(String status, Integer familyId, Integer categoryId);

	//カテゴリ順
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

	//整理したタスクリスト
	@Query("SELECT t FROM Task t "
			+ "WHERE t.familyId = :familyId "
			+ "ORDER BY CASE t.status "
			+ "WHEN 'rejected' THEN 1 "
			+ "WHEN 'pending' THEN 2 "
			+ "WHEN 'done' THEN 3 "
			+ "WHEN 'approved' THEN 4 "
			+ "ELSE 99 END, "
			+ "t.pointValue DESC, "
			+ "t.dueDate ASC, "
			+ "t.id ASC")
	List<Task> findSorted(Integer familyId);

	//完了
	@Query("SELECT t FROM Task t "
			+ "WHERE t.familyId = :familyId AND t.status = 'done' "
			+ "ORDER BY "
			+ "t.pointValue DESC, "
			+ "t.dueDate ASC, "
			+ "t.id ASC")
	List<Task> findSortedFinished(Integer familyId);

	//未完了
	@Query("SELECT t FROM Task t "
			+ "WHERE t.familyId = :familyId AND t.status = 'pending'"
			+ "ORDER BY t.pointValue DESC, "
			+ "t.dueDate ASC, "
			+ "t.id ASC")
	List<Task> findSortedUnfinished(Integer familyId);

	//未完了＋期限過ぎ
	@Query("SELECT t FROM Task t "
			+ "WHERE t.familyId = :familyId AND t.status = 'pending' AND t.dueDate < CURRENT_DATE "
			+ "ORDER BY t.pointValue DESC, t.dueDate ASC, t.id ASC")
	List<Task> findSortedUnfinishedAndOverdue(Integer familyId);

	// 優先度順（高→低）
	@Query("SELECT t FROM Task t "
			+ "WHERE t.familyId = :familyId "
			+ "ORDER BY CASE t.priority "
			+ "WHEN 'high' THEN 1 "
			+ "WHEN 'medium' THEN 2 "
			+ "WHEN 'low' THEN 3 END ASC, t.dueDate ASC")
	List<Task> findSortedByPriorityDesc(@Param("familyId") Integer familyId);

	// 優先度順（低→高）
	@Query("SELECT t FROM Task t "
			+ "WHERE t.familyId = :familyId "
			+ "ORDER BY CASE t.priority "
			+ "WHEN 'low' THEN 1 "
			+ "WHEN 'medium' THEN 2 "
			+ "WHEN 'high' THEN 3 END ASC, t.dueDate ASC")
	List<Task> findSortedByPriorityAsc(@Param("familyId") Integer familyId);

	// 期限近い順
	@Query("SELECT t FROM Task t "
			+ "WHERE t.familyId = :familyId AND t.dueDate "
			+ "IS NOT NULL "
			+ "ORDER BY t.dueDate ASC")
	List<Task> findSortedByDueDateAsc(@Param("familyId") Integer familyId);

	// 期限遠い順
	@Query("SELECT t FROM Task t "
			+ "WHERE t.familyId = :familyId "
			+ "AND t.dueDate "
			+ "IS NOT NULL ORDER BY t.dueDate DESC")
	List<Task> findSortedByDueDateDesc(@Param("familyId") Integer familyId);

	// ステータス順
	@Query("SELECT t FROM Task t "
			+ "WHERE t.familyId = :familyId "
			+ "ORDER BY CASE t.status "
			+ "WHEN 'pending' THEN 1 "
			+ "WHEN 'done' THEN 2 "
			+ "WHEN 'approved' THEN 3 "
			+ "WHEN 'rejected' THEN 4 END ASC")
	List<Task> findSortedByStatus(@Param("familyId") Integer familyId);

	// カテゴリ＋優先度
	@Query("SELECT t FROM Task t "
			+ "WHERE t.familyId = :familyId AND t.categoryId = :categoryId "
			+ "ORDER BY CASE t.priority "
			+ "WHEN 'high' THEN 1 "
			+ "WHEN 'medium' THEN 2 "
			+ "WHEN 'low' THEN 3 END ASC")
	List<Task> findSortedByCategoryAndPriority(@Param("familyId") Integer familyId,
			@Param("categoryId") Integer categoryId);

}