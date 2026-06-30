package com.example.entity;

/**
 * ==============================
 * 点赞记录实体
 * ==============================
 *
 * 【设计说明】
 * 点赞采用"记录表"模式——每次点赞插入一条记录，(postId, userId) 联合唯一
 * 可以防止重复点赞。取消点赞时删除该记录，同时更新 post 表的 like_count。
 *
 * 【为什么不用简单的计数器？】
 * 如果只在 post 表存一个 like_count 字段：
 *   1. 无法知道谁点了赞
 *   2. 用户可能无限刷赞
 *   3. 无法实现"取消点赞"功能
 * 使用独立记录表可以解决以上所有问题。
 *
 * 【对应数据库表】like_record 表
 */
public class Like {
    private Integer id;           // 主键
    private Integer postId;       // 帖子ID
    private Integer userId;       // 点赞用户ID
    private String time;          // 点赞时间

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getPostId() {
        return postId;
    }

    public void setPostId(Integer postId) {
        this.postId = postId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }
}
