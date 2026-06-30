package com.example.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.example.common.config.RabbitMQConfig;
import com.example.entity.Like;
import com.example.mapper.LikeMapper;
import com.example.mapper.PostMapper;
import jakarta.annotation.Resource;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class LikeService {

    @Resource
    private LikeMapper likeMapper;
    @Resource
    private PostMapper postMapper;
    @Resource
    private RabbitTemplate rabbitTemplate;
    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    /**
     * 点赞/取消点赞
     * @return true-已点赞, false-已取消
     */
    public boolean toggle(Integer postId, Integer userId) {
        String lockKey = "lock:like:" + userId + ":" + postId;
        Boolean locked = redisTemplate.opsForValue()
                .setIfAbsent(lockKey, "1", 3, TimeUnit.SECONDS);
        if (Boolean.FALSE.equals(locked)) {
            // 重复请求，直接返回当前状态
            return likeMapper.selectByPostIdAndUserId(postId, userId) != null;
        }

        try {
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
    //            likeMapper.insert(like);
    //            postMapper.incrementLikeCount(postId);
                //创建一个 Map 键值对集合
                Map<String, Object> msg = new HashMap<>();
                msg.put("postId", postId);
                msg.put("userId", userId);
                msg.put("action", ObjectUtil.isNotNull(dbLike) ? "unlike" : "like");
                //rabbitTemplate.convertAndSend(队列, 消息)
                //                  ↑
                //       convert = 把 HashMap 转成 JSON 字符串
                //       AndSend = 然后发送到队列
                rabbitTemplate.convertAndSend(RabbitMQConfig.LIKE_QUEUE, msg);
                return true;
            }
        } finally {
                redisTemplate.delete(lockKey);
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
