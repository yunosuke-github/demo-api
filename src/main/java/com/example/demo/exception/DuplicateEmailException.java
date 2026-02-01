package com.example.demo.exception;

public class DuplicateEmailException extends RuntimeException {

  public DuplicateEmailException(String email) {
    super("このメールアドレスは既に登録されています: " + email);
  }

}
