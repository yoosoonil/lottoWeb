package com.example.todo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * Thymeleaf 화면(할 일 등록/수정)에서 사용하는 폼 바인딩 객체.
 * 소유자(userId)는 세션에서 가져오므로 폼에는 포함하지 않는다.
 */
@Getter
@Setter
public class TodoFormDto {

    @NotBlank(message = "할 일 내용을 입력해주세요.")
    private String title;

    private boolean completed;
}
