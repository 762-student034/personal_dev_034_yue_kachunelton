package com.example.demo.data;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import lombok.Data;

@Data
public class AccountEditForm {

    @NotBlank(message = "名前は必須です")
    private String name;

    @NotBlank(message = "メールは必須です")
    @Email(message = "メール形式が正しくありません")
    private String email;

    private String password;

    private String passwordConfirm;
}

