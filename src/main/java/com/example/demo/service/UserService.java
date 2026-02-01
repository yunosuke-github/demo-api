package com.example.demo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.User;
import com.example.demo.exception.DuplicateEmailException;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.repository.UserRepository;

@Service
public class UserService {

  @Autowired
  UserRepository userRepository;

  @Transactional
  public User createUser(User user) {
    if (userRepository.existsByEmail(user.getEmail())) {
      throw new DuplicateEmailException(user.getEmail());
    }
    return userRepository.save(user);
  }

  public List<User> getUsers() {
    return userRepository.findAll();
  }

  public Page<User> getUsersWithPagination(Pageable pageable) {
    return userRepository.findAll(pageable);
  }

  public User getUserById(Long id) {
    return userRepository.findById(id)
        .orElseThrow(() -> new UserNotFoundException(id));
  }

  public User getUserByEmail(String email) {
    return userRepository.findByEmail(email)
        .orElseThrow(() -> new UserNotFoundException("メールアドレスに該当するユーザーが見つかりません: " + email));
  }

  public List<User> searchUsersByName(String name) {
    return userRepository.findByNameContaining(name);
  }

  public List<User> searchUsers(String keyword) {
    return userRepository.findByNameContainingOrEmailContaining(keyword, keyword);
  }

  @Transactional
  public User updateUser(Long id, User user) {
    User currentUser = userRepository.findById(id)
        .orElseThrow(() -> new UserNotFoundException(id));

    if (!currentUser.getEmail().equals(user.getEmail()) && userRepository.existsByEmail(user.getEmail())) {
      throw new DuplicateEmailException(user.getEmail());
    }

    currentUser.setName(user.getName());
    currentUser.setEmail(user.getEmail());
    return userRepository.save(currentUser);
  }

  @Transactional
  public void deleteUser(Long id) {
    if (!userRepository.existsById(id)) {
      throw new UserNotFoundException(id);
    }
    userRepository.deleteById(id);
  }

  public long countUsers() {
    return userRepository.count();
  }

}
