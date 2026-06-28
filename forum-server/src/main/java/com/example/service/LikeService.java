package com.example.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.example.entity.Like;
import com.example.mapper.LikeMapper;
import com.example.mapper.PostMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class LikeService {

    @Resource
    private LikeMapper likeMapper;
    @Resource
    private PostMapper postMapper;

    /**
     * 点赞/取消点赞
     * @return true-已点赞, false-已取消
     */
    public boolean toggle(Integer postId, Integer userId) {
        Like dbLike = likeMapper.selectByPostIdAndUserId(postId, userId);
        if (ObjectUtil.isNotNull(dbLike)) {
            // 已点赞，取消
            likeMapper.deleteByPostIdAndUserId(postId, userId);
            postMapper.decrementLikeCount(postId);
            return false;
        } else {
            // 未点赞，点赞
            Like like = new Like();
            like.setPostId(postId);
            like.setUserId(userId);
            like.setTime(DateUtil.formatDateTime(new Date()));
            likeMapper.insert(like);
            postMapper.incrementLikeCount(postId);
            return true;
        }
    }

    /**
     * 检查当前用户是否已点赞
     */
    public boolean check(Integer postId, Integer userId) {
        Like dbLike = likeMapper.selectByPostIdAndUserId(postId, userId);
        return ObjectUtil.isNotNull(dbLike);
    }
}
