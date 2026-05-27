package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.User;


public interface UserRepository extends JpaRepository<User, Integer> {
    User findByEmail(String email);
    boolean existsByEmail(String email);
    User findByFamilyIdAndRole(Integer id, String role);
	boolean existsByFamilyIdAndRole(Integer familyId, String string);
}
