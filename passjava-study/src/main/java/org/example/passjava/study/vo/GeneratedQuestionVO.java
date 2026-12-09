package org.example.passjava.study.vo;

import lombok.Data;

import java.util.Date;

@Data
public class GeneratedQuestionVO {
    private Long id;

    private String title;

    private String targetKnowledge;

    private String difficulty;

    private Date createTime;
}