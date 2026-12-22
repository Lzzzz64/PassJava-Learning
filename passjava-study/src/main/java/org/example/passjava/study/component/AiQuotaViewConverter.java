package org.example.passjava.study.component;

import org.example.passjava.study.entity.AiQuotaItem;
import org.example.passjava.study.entity.AiQuotaSnapshot;
import org.example.passjava.study.enums.AiAction;

import java.util.List;

public final class AiQuotaViewConverter {

    private AiQuotaViewConverter() {
    }

    // ==========================================
    // 1. 转换全部AI额度
    // ==========================================

    public static List<AiQuotaItem> toItems(
            AiQuotaSnapshot snapshot
    ) {

        return List.of(

                buildItem(
                        AiAction.SCORE,
                        snapshot.getScoreLimit(),
                        snapshot.getScoreCount()
                ),

                buildItem(
                        AiAction.PROFILE,
                        snapshot.getProfileLimit(),
                        snapshot.getProfileCount()
                ),

                buildItem(
                        AiAction.PRACTICE,
                        snapshot.getPracticeLimit(),
                        snapshot.getPracticeCount()
                ),

                buildItem(
                        AiAction.ADVISOR,
                        snapshot.getAdvisorLimit(),
                        snapshot.getAdvisorCount()
                )
        );
    }

    // ==========================================
    // 2. 转换单个AI功能额度
    // ==========================================

    private static AiQuotaItem buildItem(
            AiAction action,
            int limit,
            int used
    ) {

        return new AiQuotaItem(
                action.name(),
                action.getDescription(),
                limit,
                used,
                Math.max(0, limit - used)
        );
    }
}