package com.example.todo.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class LottoResultDto {

    private String returnValue;
    private Integer drwNo;
    private String drwNoDate;
    private Integer drwtNo1;
    private Integer drwtNo2;
    private Integer drwtNo3;
    private Integer drwtNo4;
    private Integer drwtNo5;
    private Integer drwtNo6;
    private Integer bnusNo;

    public boolean isSuccess() {
        return "success".equals(returnValue);
    }

    public List<Integer> getNumbers() {
        return List.of(drwtNo1, drwtNo2, drwtNo3, drwtNo4, drwtNo5, drwtNo6);
    }
}
