package com.example.demo.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.example.demo.entity.User;
import com.example.demo.exception.DuplicateEmailException;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(UserController.class)
class UserControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockBean
  private UserService userService;

  @Autowired
  private ObjectMapper objectMapper;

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
  @DisplayName("POST /api/users - ユーザー作成成功")
  void createUser_Success() throws Exception {
    when(userService.createUser(any(User.class))).thenReturn(testUser);

    mockMvc.perform(post("/api/users")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(testUser)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(1L))
        .andExpect(jsonPath("$.name").value("テストユーザー"))
        .andExpect(jsonPath("$.email").value("test@example.com"));
  }

  @Test
  @DisplayName("POST /api/users - バリデーションエラー（名前が空）")
  void createUser_ValidationError_EmptyName() throws Exception {
    User invalidUser = User.builder()
        .name("")
        .email("test@example.com")
        .build();

    mockMvc.perform(post("/api/users")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(invalidUser)))
        .andExpect(status().isBadRequest());
  }

  @Test
  @DisplayName("POST /api/users - バリデーションエラー（不正なメール形式）")
  void createUser_ValidationError_InvalidEmail() throws Exception {
    User invalidUser = User.builder()
        .name("テストユーザー")
        .email("invalid-email")
        .build();

    mockMvc.perform(post("/api/users")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(invalidUser)))
        .andExpect(status().isBadRequest());
  }

  @Test
  @DisplayName("POST /api/users - メールアドレス重複エラー")
  void createUser_DuplicateEmail() throws Exception {
    when(userService.createUser(any(User.class)))
        .thenThrow(new DuplicateEmailException("test@example.com"));

    mockMvc.perform(post("/api/users")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(testUser)))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.message").exists());
  }

  @Test
  @DisplayName("GET /api/users - 全ユーザー取得")
  void getUsers_Success() throws Exception {
    User user2 = User.builder()
        .id(2L)
        .name("ユーザー2")
        .email("user2@example.com")
        .build();
    List<User> users = Arrays.asList(testUser, user2);

    when(userService.getUsers()).thenReturn(users);

    mockMvc.perform(get("/api/users"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].name").value("テストユーザー"))
        .andExpect(jsonPath("$[1].name").value("ユーザー2"));
  }

  @Test
  @DisplayName("GET /api/users/page - ページネーション付きユーザー取得")
  void getUsersWithPagination_Success() throws Exception {
    Page<User> page = new PageImpl<>(Arrays.asList(testUser));
    when(userService.getUsersWithPagination(any(Pageable.class))).thenReturn(page);

    mockMvc.perform(get("/api/users/page")
        .param("page", "0")
        .param("size", "10"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content.length()").value(1))
        .andExpect(jsonPath("$.totalElements").value(1));
  }

  @Test
  @DisplayName("GET /api/users/{id} - ID指定ユーザー取得")
  void getUserById_Success() throws Exception {
    when(userService.getUserById(1L)).thenReturn(testUser);

    mockMvc.perform(get("/api/users/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1L))
        .andExpect(jsonPath("$.name").value("テストユーザー"));
  }

  @Test
  @DisplayName("GET /api/users/{id} - ユーザーが見つからない")
  void getUserById_NotFound() throws Exception {
    when(userService.getUserById(999L)).thenThrow(new UserNotFoundException(999L));

    mockMvc.perform(get("/api/users/999"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.message").exists());
  }

  @Test
  @DisplayName("GET /api/users/email/{email} - メールアドレス指定ユーザー取得")
  void getUserByEmail_Success() throws Exception {
    when(userService.getUserByEmail("test@example.com")).thenReturn(testUser);

    mockMvc.perform(get("/api/users/email/test@example.com"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value("test@example.com"));
  }

  @Test
  @DisplayName("GET /api/users/search - キーワード検索")
  void searchUsers_Success() throws Exception {
    when(userService.searchUsers("test")).thenReturn(Arrays.asList(testUser));

    mockMvc.perform(get("/api/users/search")
        .param("keyword", "test"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1));
  }

  @Test
  @DisplayName("GET /api/users/search/name - 名前で検索")
  void searchUsersByName_Success() throws Exception {
    when(userService.searchUsersByName("テスト")).thenReturn(Arrays.asList(testUser));

    mockMvc.perform(get("/api/users/search/name")
        .param("name", "テスト"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].name").value("テストユーザー"));
  }

  @Test
  @DisplayName("PUT /api/users/{id} - ユーザー更新")
  void updateUser_Success() throws Exception {
    User updatedUser = User.builder()
        .id(1L)
        .name("更新されたユーザー")
        .email("updated@example.com")
        .build();

    when(userService.updateUser(eq(1L), any(User.class))).thenReturn(updatedUser);

    mockMvc.perform(put("/api/users/1")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(updatedUser)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("更新されたユーザー"))
        .andExpect(jsonPath("$.email").value("updated@example.com"));
  }

  @Test
  @DisplayName("PUT /api/users/{id} - ユーザーが見つからない")
  void updateUser_NotFound() throws Exception {
    when(userService.updateUser(eq(999L), any(User.class)))
        .thenThrow(new UserNotFoundException(999L));

    mockMvc.perform(put("/api/users/999")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(testUser)))
        .andExpect(status().isNotFound());
  }

  @Test
  @DisplayName("DELETE /api/users/{id} - ユーザー削除")
  void deleteUser_Success() throws Exception {
    doNothing().when(userService).deleteUser(1L);

    mockMvc.perform(delete("/api/users/1"))
        .andExpect(status().isNoContent());

    verify(userService).deleteUser(1L);
  }

  @Test
  @DisplayName("DELETE /api/users/{id} - ユーザーが見つからない")
  void deleteUser_NotFound() throws Exception {
    doThrow(new UserNotFoundException(999L)).when(userService).deleteUser(999L);

    mockMvc.perform(delete("/api/users/999"))
        .andExpect(status().isNotFound());
  }

  @Test
  @DisplayName("GET /api/users/count - ユーザー数カウント")
  void countUsers_Success() throws Exception {
    when(userService.countUsers()).thenReturn(5L);

    mockMvc.perform(get("/api/users/count"))
        .andExpect(status().isOk())
        .andExpect(content().string("5"));
  }

}
