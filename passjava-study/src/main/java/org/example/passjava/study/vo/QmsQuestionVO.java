package org.example.passjava.study.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class QmsQuestionVO {
    private Long id;
    private String title;
    private String answer;
}