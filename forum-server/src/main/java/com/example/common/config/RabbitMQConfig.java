package com.example.common.config;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitMQConfig {
    /** 点赞队列 */
    public static final String LIKE_QUEUE = "forum.like.queue";
    /** 评论队列 */
    public static final String COMMENT_QUEUE = "forum.comment.queue";
    /** 浏览量队列 */
    public static final String VIEW_QUEUE = "forum.view.queue";

    @Bean
    public Queue likeQueue() {
        return new Queue(LIKE_QUEUE, true);  // true = 持久化队列
    }

    @Bean
    public Queue commentQueue() {
        return new Queue(COMMENT_QUEUE, true);
    }

    @Bean
    public Queue viewQueue() {
        return new Queue(VIEW_QUEUE, true);
    }

}
