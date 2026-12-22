package org.example.passjava.study.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.example.passjava.study.entity.AiQuotaItem;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
public class AiQuotaQueryVO {
    /**
     * 当前额度统计日期
     */
    private LocalDate usageDate;

    /**
     * 各AI功能的额度信息
     */
    private List<AiQuotaItem> quotas;
}
