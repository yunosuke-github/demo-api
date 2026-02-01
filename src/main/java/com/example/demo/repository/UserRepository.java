package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

  List<User> findByNameContaining(String name);

  Optional<User> findByEmail(String email);

  List<User> findByNameContainingOrEmailContaining(String name, String email);

  Page<User> findAll(Pageable pageable);

  boolean existsByEmail(String email);

}
