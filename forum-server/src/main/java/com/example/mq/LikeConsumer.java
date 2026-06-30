package com.example.mq;

import com.example.mapper.LikeMapper;
import com.example.mapper.PostMapper;
import jakarta.annotation.Resource;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import com.example.common.config.RabbitMQConfig;

import java.util.Map;

@Component
public class LikeConsumer {

    @Resource
    private LikeMapper likeMapper;
    @Resource
    private PostMapper postMapper;

    @RabbitListener(queues = RabbitMQConfig.LIKE_QUEUE)
    public void handleLike(Map<String, Object> msg) {
        Integer postId = (Integer) msg.get("postId");
        Integer userId = (Integer) msg.get("userId");
        String action = (String) msg.get("action");

        if ("like".equals(action)) {
            // 这里写插入点赞记录的代码
            // 比如 new Like() → likeMapper.insert(like)
            // 自己参考 LikeService 里原来的 insert 代码
            postMapper.incrementLikeCount(postId);
        } else {
            // 这里写删除点赞记录的代码
            postMapper.decrementLikeCount(postId);
        }
    }
}