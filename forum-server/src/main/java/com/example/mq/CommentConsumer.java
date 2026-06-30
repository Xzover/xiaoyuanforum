package com.example.mq;
import com.example.mapper.PostMapper;
import jakarta.annotation.Resource;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import com.example.common.config.RabbitMQConfig;

@Component
public class CommentConsumer {

    @Resource
    private PostMapper postMapper;

    @RabbitListener(queues = RabbitMQConfig.COMMENT_QUEUE)//监听这个队列
    public void handleComment(Integer postId) {
        postMapper.incrementCommentCount(postId);
    }
}
