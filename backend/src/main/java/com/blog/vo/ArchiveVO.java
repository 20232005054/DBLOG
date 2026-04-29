package com.blog.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 文章归档 VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArchiveVO {
    
    /**
     * 年份
     */
    private Integer year;
    
    /**
     * 月份列表
     */
    private List<MonthArchive> months;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MonthArchive {
        /**
         * 月份
         */
        private Integer month;
        
        /**
         * 文章列表
         */
        private List<ArticleSimpleVO> articles;
    }
}
