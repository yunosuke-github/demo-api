package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.example.demo.entity.User;
import com.example.demo.exception.DuplicateEmailException;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

  @Mock
  private UserRepository userRepository;

  @InjectMocks
  private UserService userService;

  private User testUser;

  @BeforeEach
  void setUp() {
    testUser = User.builder()
        .id(1L)
        .name("テストユーザー")
        .email("test@example.com")
        .build();
  }

  @Test
  @DisplayName("ユーザー作成 - 正常系")
  void createUser_Success() {
    when(userRepository.existsByEmail(anyString())).thenReturn(false);
    when(userRepository.save(any(User.class))).thenReturn(testUser);

    User result = userService.createUser(testUser);

    assertNotNull(result);
    assertEquals("テストユーザー", result.getName());
    assertEquals("test@example.com", result.getEmail());
    verify(userRepository).save(any(User.class));
  }

  @Test
  @DisplayName("ユーザー作成 - メールアドレス重複エラー")
  void createUser_DuplicateEmail() {
    when(userRepository.existsByEmail(anyString())).thenReturn(true);

    assertThrows(DuplicateEmailException.class, () -> {
      userService.createUser(testUser);
    });

    verify(userRepository, never()).save(any(User.class));
  }

  @Test
  @DisplayName("全ユーザー取得")
  void getUsers_Success() {
    User user2 = User.builder()
        .id(2L)
        .name("ユーザー2")
        .email("user2@example.com")
        .build();

    when(userRepository.findAll()).thenReturn(Arrays.asList(testUser, user2));

    List<User> result = userService.getUsers();

    assertEquals(2, result.size());
    verify(userRepository).findAll();
  }

  @Test
  @DisplayName("ページネーション付きユーザー取得")
  void getUsersWithPagination_Success() {
    Pageable pageable = PageRequest.of(0, 10);
    Page<User> page = new PageImpl<>(Arrays.asList(testUser));
    when(userRepository.findAll(pageable)).thenReturn(page);

    Page<User> result = userService.getUsersWithPagination(pageable);

    assertEquals(1, result.getTotalElements());
    verify(userRepository).findAll(pageable);
  }

  @Test
  @DisplayName("ID指定ユーザー取得 - 正常系")
  void getUserById_Success() {
    when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

    User result = userService.getUserById(1L);

    assertNotNull(result);
    assertEquals(1L, result.getId());
    verify(userRepository).findById(1L);
  }

  @Test
  @DisplayName("ID指定ユーザー取得 - ユーザーが見つからない")
  void getUserById_NotFound() {
    when(userRepository.findById(999L)).thenReturn(Optional.empty());

    assertThrows(UserNotFoundException.class, () -> {
      userService.getUserById(999L);
    });
  }

  @Test
  @DisplayName("メールアドレス指定ユーザー取得 - 正常系")
  void getUserByEmail_Success() {
    when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));

    User result = userService.getUserByEmail("test@example.com");

    assertNotNull(result);
    assertEquals("test@example.com", result.getEmail());
  }

  @Test
  @DisplayName("メールアドレス指定ユーザー取得 - ユーザーが見つからない")
  void getUserByEmail_NotFound() {
    when(userRepository.findByEmail("notfound@example.com")).thenReturn(Optional.empty());

    assertThrows(UserNotFoundException.class, () -> {
      userService.getUserByEmail("notfound@example.com");
    });
  }

  @Test
  @DisplayName("名前でユーザー検索")
  void searchUsersByName_Success() {
    when(userRepository.findByNameContaining("テスト")).thenReturn(Arrays.asList(testUser));

    List<User> result = userService.searchUsersByName("テスト");

    assertEquals(1, result.size());
    assertTrue(result.get(0).getName().contains("テスト"));
  }

  @Test
  @DisplayName("キーワードでユーザー検索")
  void searchUsers_Success() {
    when(userRepository.findByNameContainingOrEmailContaining("test", "test"))
        .thenReturn(Arrays.asList(testUser));

    List<User> result = userService.searchUsers("test");

    assertEquals(1, result.size());
  }

  @Test
  @DisplayName("ユーザー更新 - 正常系")
  void updateUser_Success() {
    User updatedUser = User.builder()
        .name("更新されたユーザー")
        .email("updated@example.com")
        .build();

    when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
    when(userRepository.existsByEmail("updated@example.com")).thenReturn(false);
    when(userRepository.save(any(User.class))).thenReturn(updatedUser);

    User result = userService.updateUser(1L, updatedUser);

    assertNotNull(result);
    verify(userRepository).save(any(User.class));
  }

  @Test
  @DisplayName("ユーザー更新 - ユーザーが見つからない")
  void updateUser_NotFound() {
    when(userRepository.findById(999L)).thenReturn(Optional.empty());

    assertThrows(UserNotFoundException.class, () -> {
      userService.updateUser(999L, testUser);
    });
  }

  @Test
  @DisplayName("ユーザー更新 - メールアドレス重複エラー")
  void updateUser_DuplicateEmail() {
    User existingUser = User.builder()
        .id(1L)
        .name("テストユーザー")
        .email("original@example.com")
        .build();

    User updatedUser = User.builder()
        .name("更新されたユーザー")
        .email("duplicate@example.com")
        .build();

    when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
    when(userRepository.existsByEmail("duplicate@example.com")).thenReturn(true);

    assertThrows(DuplicateEmailException.class, () -> {
      userService.updateUser(1L, updatedUser);
    });
  }

  @Test
  @DisplayName("ユーザー削除 - 正常系")
  void deleteUser_Success() {
    when(userRepository.existsById(1L)).thenReturn(true);
    doNothing().when(userRepository).deleteById(1L);

    assertDoesNotThrow(() -> userService.deleteUser(1L));
    verify(userRepository).deleteById(1L);
  }

  @Test
  @DisplayName("ユーザー削除 - ユーザーが見つからない")
  void deleteUser_NotFound() {
    when(userRepository.existsById(999L)).thenReturn(false);

    assertThrows(UserNotFoundException.class, () -> {
      userService.deleteUser(999L);
    });

    verify(userRepository, never()).deleteById(anyLong());
  }

  @Test
  @DisplayName("ユーザー数カウント")
  void countUsers_Success() {
    when(userRepository.count()).thenReturn(5L);

    long result = userService.countUsers();

    assertEquals(5L, result);
  }

}
