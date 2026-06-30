package com.example.controller;

import cn.hutool.core.util.ObjectUtil;
import com.example.common.Result;
import com.example.entity.Account;
import com.example.entity.Comment;
import com.example.service.CommentService;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/comment")
public class CommentController {

    @Resource
    private CommentService commentService;

    @PostMapping("/add")
    public Result add(@RequestBody Comment comment) {
        Account currentUser = TokenUtils.getCurrentUser();
        if (ObjectUtil.isNotNull(currentUser)) {
            comment.setUserId(currentUser.getId());
            comment.setUserName(currentUser.getName());
        }
        commentService.add(comment);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        // 权限校验：只有作者本人或管理员可以删除
        Account currentUser = TokenUtils.getCurrentUser();
        Comment comment = commentService.selectById(id);
        if (comment == null) {
            return Result.error("5004", "评论不存在");
        }
        if (!currentUser.getId().equals(comment.getUserId()) && !"ADMIN".equals(currentUser.getRole())) {
            return Result.error("5005", "无权删除他人评论");
        }
        commentService.deleteById(id);
        return Result.success();
    }

    @GetMapping("/selectByPostId/{postId}")
    public Result selectByPostId(@PathVariable Integer postId) {
        return Result.success(commentService.selectByPostId(postId));
    }

    /**
     * 管理员：分页查询评论（支持按内容/帖子ID/用户ID过滤）
     */
    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(required = false) String content,
                             @RequestParam(required = false) Integer postId,
                             @RequestParam(required = false) Integer userId,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Comment> pageInfo = commentService.selectPage(content, postId, userId, pageNum, pageSize);
        return Result.success(pageInfo);
    }
}
