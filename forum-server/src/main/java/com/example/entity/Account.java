package com.example.entity;

/**
 * ==============================
 * 账号抽象父类
 * ==============================
 *
 * 【设计思路】
 * Admin（管理员）和 User（普通用户）都能登录系统，它们有大量公共字段。
 * 所以把这些公共字段抽取到 Account 父类中，子类通过 extends 继承，避免重复代码。
 * 这叫做"抽取公共属性到父类"的设计模式。
 *
 * 【字段说明】
 * - id         : 主键，数据库自增
 * - username   : 登录用户名
 * - password   : 登录密码（明文存储，课设简化处理）
 * - name       : 显示昵称
 * - role       : 角色标识（ADMIN / USER），用于区分管理员和普通用户
 * - newPassword: 修改密码时，前端传入的新密码（非数据库字段，仅用于接收参数）
 * - token      : JWT令牌（非数据库字段，登录成功后生成并返回给前端）
 */
public class Account {
    private Integer id;
    private String username;
    private String password;
    private String name;
    private String role;
    private String newPassword;
    private String token;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}
