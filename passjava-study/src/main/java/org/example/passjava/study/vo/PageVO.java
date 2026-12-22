package org.example.passjava.study.vo;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageVO<T> {
    private long current;
    private long size;
    private long total;
    private long pages;
    private List<T> records;

    /**
     * 将 MyBatis-Plus 分页对象转换为统一分页响应
     */
    public static <T> PageVO<T> of(IPage<T> page) {
        return new PageVO<>(
                page.getCurrent(),
                page.getSize(),
                page.getTotal(),
                page.getPages(),
                page.getRecords()
        );
    }
}
