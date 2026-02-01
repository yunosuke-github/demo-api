package com.example.demo.exception;

public class UserNotFoundException extends RuntimeException {

  public UserNotFoundException(Long id) {
    super("ユーザーが見つかりません: ID = " + id);
  }

  public UserNotFoundException(String message) {
    super(message);
  }

}
