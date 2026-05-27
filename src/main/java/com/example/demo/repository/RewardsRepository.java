package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Reward;

public interface RewardsRepository extends JpaRepository <Reward, Integer> {

	List<Reward> findByFamilyIdAndAvailabilityAndStatusIn(Integer id, String availability, List<String> statuses);
	List<Reward> findByFamilyId(Integer id);
	List<Reward> findByFamilyIdAndStatus(Integer familyId, String status);
}
