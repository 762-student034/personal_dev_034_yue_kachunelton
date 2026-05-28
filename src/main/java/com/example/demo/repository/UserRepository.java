package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.User;


public interface UserRepository extends JpaRepository<User, Integer> {
    User findByEmail(String email);
    boolean existsByEmail(String email);
    User findOneByFamilyIdAndRole(Integer id, String role);
    List<User> findAllByFamilyIdAndRole(Integer familyId, String role);
	boolean existsByFamilyIdAndRole(Integer familyId, String role);
}
