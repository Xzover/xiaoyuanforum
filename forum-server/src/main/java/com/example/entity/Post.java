package com.example.entity;

/**
 * ==============================
 * 帖子实体（论坛核心）
 * ==============================
 *
 * 【功能说明】
 * 帖子是论坛的最核心数据。用户可以发布帖子到指定板块，
 * 帖子包含富文本内容、支持浏览计数、点赞计数、评论计数、置顶等。
 *
 * 【冗余字段说明】
 * userName 和 categoryName 是冗余字段——虽然可以通过 userId 和 categoryId
 * 关联查询到名称，但冗余存储可以避免每次列表查询都要 JOIN 两张表，
 * 以少量存储空间换取查询性能。这在课设级别的项目里是非常实用的优化手段。
 *
 * 【status 状态说明】
 * APPROVED = 审核通过（默认），PENDING = 待审核（可扩展为内容审核功能）
 *
 * 【对应数据库表】post 表
 */
public class Post {
    private Integer id;            // 主键
    private String title;          // 帖子标题
    private String content;        // 帖子内容（富文本HTML）
    private Integer userId;        // 发布者ID
    private String userName;       // 发布者昵称（冗余字段，免JOIN查询）
    private Integer categoryId;    // 所属板块ID
    private String categoryName;   // 所属板块名称（冗余字段）
    private String cover;          // 封面图片URL（预留）
    private String tags;           // 标签（逗号分隔，预留）
    private Integer viewCount;     // 浏览量
    private Integer likeCount;     // 点赞数
    private Integer commentCount;  // 评论数
    private Integer isTop;         // 是否置顶（0=否，1=是）
    private String status;         // 状态（APPROVED=已通过，PENDING=待审核）
    private String time;           // 发布时间（字符串存储，格式：yyyy-MM-dd HH:mm:ss）

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getCover() {
        return cover;
    }

    public void setCover(String cover) {
        this.cover = cover;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public Integer getViewCount() {
        return viewCount;
    }

    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }

    public Integer getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(Integer likeCount) {
        this.likeCount = likeCount;
    }

    public Integer getCommentCount() {
        return commentCount;
    }

    public void setCommentCount(Integer commentCount) {
        this.commentCount = commentCount;
    }

    public Integer getIsTop() {
        return isTop;
    }

    public void setIsTop(Integer isTop) {
        this.isTop = isTop;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }
}
