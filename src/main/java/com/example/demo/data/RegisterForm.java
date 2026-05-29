package com.example.demo.data;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class RegisterForm {

    @NotBlank(message = "ユーザー名は必須です")
    private String name;

    @NotBlank(message = "メールは必須です")
    @Email(message = "メール形式が正しくありません")
    private String email;

    @Size(min = 8, message = "パスワードは8文字以上で入力してください")
    @NotBlank(message = "パスワードは必須です")
    private String password;

    @NotBlank(message = "パスワードは必須です")
    private String passwordConfirm;
    
    private String role;

    // getters & setters
}


