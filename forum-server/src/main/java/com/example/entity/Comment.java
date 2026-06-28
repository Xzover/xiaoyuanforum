package com.example.entity;

import java.util.List;

/**
 * ==============================
 * 评论实体
 * ==============================
 *
 * 【设计说明】
 * 支持楼中楼——通过 parentId 关联父评论，NULL 表示顶级评论。
 * replyToUserName 是查询时通过 LEFT JOIN 父评论填充的非数据库字段。
 * children 是树形渲染时前端/后端组装的非数据库字段。
 *
 * 【关联关系】
 * 一个帖子（post）可以有多个评论（comment）—— 一对多关系
 * 一个评论（comment）可以有多个子回复——自引用关系（parentId → id）
 *
 * 【对应数据库表】comment 表
 */
public class Comment {
    private Integer id;             // 主键
    private String content;         // 评论内容（纯文本）
    private Integer postId;         // 所属帖子ID（外键关联 post.id）
    private Integer userId;         // 评论者ID
    private String userName;        // 评论者昵称（冗余字段）
    private String time;            // 评论时间

    // === 楼中楼数据库字段 ===
    private Integer parentId;       // 父评论ID（NULL=顶级评论）

    // === 非数据库字段（查询时填充） ===
    private String replyToUserName; // 被回复人昵称（LEFT JOIN 父评论获取）
    private List<Comment> children; // 子回复列表（前端树形渲染用）

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Integer getPostId() { return postId; }
    public void setPostId(Integer postId) { this.postId = postId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public Integer getParentId() { return parentId; }
    public void setParentId(Integer parentId) { this.parentId = parentId; }

    public String getReplyToUserName() { return replyToUserName; }
    public void setReplyToUserName(String replyToUserName) { this.replyToUserName = replyToUserName; }

    public List<Comment> getChildren() { return children; }
    public void setChildren(List<Comment> children) { this.children = children; }
}
