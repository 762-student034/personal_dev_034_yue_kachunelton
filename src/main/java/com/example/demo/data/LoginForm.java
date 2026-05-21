package com.example.demo.data;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import lombok.Data;

@Data
public class LoginForm {

    @NotBlank(message = "メールは必須です")
    @Email(message = "メール形式が正しくありません")
    private String email;

    @NotBlank(message = "パスワードは必須です")
    private String password;

    // getters/setters
}


