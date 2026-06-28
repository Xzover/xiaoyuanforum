package com.example.entity;

/**
 * ==============================
 * 板块分类实体
 * ==============================
 *
 * 【功能说明】
 * 论坛帖子按板块分类，如"学习交流"、"校园生活"、"二手交易"等。
 * sortOrder 决定板块在列表中的排列顺序。
 *
 * 【对应数据库表】category 表
 */
public class Category {
    private Integer id;           // 主键
    private String name;          // 板块名称（如"学习交流"）
    private String description;   // 板块描述
    private Integer sortOrder;    // 排序序号（数字越小越靠前）

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }
}
