package com.example.todo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TodoRequestDto {

    @NotBlank(message = "title은 필수입니다.")
    private String title;

    private boolean completed = false;

    @NotNull(message = "userId는 필수입니다.")
    private Long userId;
}
