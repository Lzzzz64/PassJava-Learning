package org.example.passjava.study.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SmsDailyStatVO {
    private LocalDate date;
    private Integer viewCount;
}
