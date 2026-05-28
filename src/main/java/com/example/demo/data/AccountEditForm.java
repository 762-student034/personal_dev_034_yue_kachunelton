package com.example.demo.data;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class AccountEditForm {

    @NotBlank(message = "名前は必須です")
    private String name;

    @NotBlank(message = "メールは必須です")
    @Email(message = "メール形式が正しくありません")
    private String email;

    // パスワードは任意（変更しない場合は空白でOK）
    @Size(min = 8, message = "パスワードは8文字以上で入力してください")
    private String password;

    private String passwordConfirm;

}


