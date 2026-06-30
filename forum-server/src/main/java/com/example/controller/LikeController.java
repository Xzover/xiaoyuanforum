package com.example.controller;

import cn.hutool.core.util.ObjectUtil;
import com.example.common.Result;
import com.example.entity.Account;
import com.example.service.LikeService;
import com.example.utils.TokenUtils;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/like")
public class LikeController {

    @Resource
    private LikeService likeService;

    /**
     * 点赞/取消点赞
     */
    @PostMapping("/toggle/{postId}")
    public Result toggle(@PathVariable Integer postId) {
        Account currentUser = TokenUtils.getCurrentUser();
        if (ObjectUtil.isNull(currentUser)) {
            return Result.error("401", "请先登录");
        }
        boolean liked = likeService.toggle(postId, currentUser.getId());
        Map<String, Object> map = new HashMap<>();
        map.put("liked", liked);
        return Result.success(map);
    }

    /**
     * 检查当前用户是否已点赞
     */
    @GetMapping("/check/{postId}")
    public Result check(@PathVariable Integer postId) {
        Account currentUser = TokenUtils.getCurrentUser();
        if (ObjectUtil.isNull(currentUser)) {
            return Result.success(false);
        }
        boolean liked = likeService.check(postId, currentUser.getId());
        return Result.success(liked);
    }
}
