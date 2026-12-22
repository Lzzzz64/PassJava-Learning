package org.example.passjava.study.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AiAction {

    SCORE("AI答题评分"),

    PROFILE("AI用户画像"),

    PRACTICE("AI专项出题"),

    ADVISOR("AI学习顾问");

    private final String description;
}