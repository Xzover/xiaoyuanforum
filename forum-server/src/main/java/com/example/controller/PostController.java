package com.example.controller;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.example.common.Result;
import com.example.entity.Account;
import com.example.entity.Post;
import com.example.service.PostService;
import com.example.utils.DeepSeekUtil;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/post")
public class PostController {

    @Resource
    private PostService postService;
    @Resource
    private DeepSeekUtil deepSeekUtil;
    @PostMapping("/add")
    public Result add(@RequestBody Post post) {
        Account currentUser = TokenUtils.getCurrentUser();
        if (ObjectUtil.isNotNull(currentUser)) {
            post.setUserId(currentUser.getId());
            post.setUserName(currentUser.getName());
        }
        post.setTime(DateUtil.formatDateTime(new Date()));
        postService.add(post);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody Post post) {
        postService.updateById(post);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        postService.deleteById(id);
        return Result.success();
    }

    @DeleteMapping("/delete/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        postService.deleteBatch(ids);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        return Result.success(postService.selectById(id));
    }

    @GetMapping("/selectAll")
    public Result selectAll(Post post) {
        return Result.success(postService.selectAll(post));
    }

    @GetMapping("/selectPage")
    public Result selectPage(Post post,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Post> pageInfo = postService.selectPage(post, pageNum, pageSize);
        return Result.success(pageInfo);
    }

    /**
     * 浏览量+1
     */
    @PutMapping("/updateView/{id}")
    public Result updateView(@PathVariable Integer id) {
        postService.updateView(id);
        return Result.success();
    }

    /**
     * 查询当前用户点赞过的帖子（分页）
     */
    @GetMapping("/selectLiked")
    public Result selectLiked(@RequestParam(defaultValue = "1") Integer pageNum,
                              @RequestParam(defaultValue = "10") Integer pageSize) {
        Account currentUser = TokenUtils.getCurrentUser();
        if (ObjectUtil.isNull(currentUser)) {
            return Result.error("401", "请先登录");
        }
        PageInfo<Post> pageInfo = postService.selectLikedPage(currentUser.getId(), pageNum, pageSize);
        return Result.success(pageInfo);
    }

    /**
     * 热门帖子
     */
    @GetMapping("/selectHot")
    public Result selectHot() {
        return Result.success(postService.selectHot());
    }

    /**
     * 置顶/取消置顶
     */
    @PutMapping("/toggleTop/{id}")
    public Result toggleTop(@PathVariable Integer id) {
        postService.toggleTop(id);
        return Result.success();
    }
    @GetMapping("/summary/{id}")
    public Result getSummary(@PathVariable Integer id) {
        Post post = postService.selectById(id);
        if (post == null) return Result.error("帖子不存在");

        // 调用 AI 生成摘要
        String summary = deepSeekUtil.summarize(post.getTitle(), post.getContent());
        return Result.success(summary);
    }
}
