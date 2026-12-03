package com.hubu.cloud.dto;

/**
 * 搜索参数DTO
 * 用于封装搜索请求的参数
 */
public class SearchParamsDTO {
    
    private String keyword;
    private String category;
    private Integer page = 1;
    private Integer size = 10;
    private String sortBy = "createTime";
    private String sortOrder = "desc";
    
    // 构造函数
    public SearchParamsDTO() {}

    public SearchParamsDTO(String keyword) {
        this.keyword = keyword;
    }

    public SearchParamsDTO(String keyword, String category, Integer page, Integer size) {
        this.keyword = keyword;
        this.category = category;
        this.page = page;
        this.size = size;
    }

    // Getters and Setters
    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page != null && page > 0 ? page : 1;
    }

    public Integer getSize() {
        return size;
    }

    public void setSize(Integer size) {
        this.size = size != null && size > 0 ? size : 10;
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    public String getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(String sortOrder) {
        this.sortOrder = sortOrder;
    }

    // 计算分页偏移量
    public int getOffset() {
        return (page - 1) * size;
    }

    @Override
    public String toString() {
        return "SearchParamsDTO{" +
                "keyword='" + keyword + '\'' +
                ", category='" + category + '\'' +
                ", page=" + page +
                ", size=" + size +
                ", sortBy='" + sortBy + '\'' +
                ", sortOrder='" + sortOrder + '\'' +
                '}';
    }
}
