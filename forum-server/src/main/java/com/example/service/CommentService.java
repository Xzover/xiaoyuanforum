package com.example.service;

import cn.hutool.core.date.DateUtil;
import com.example.common.config.RabbitMQConfig;
import com.example.entity.Comment;
import com.example.mapper.CommentMapper;
import com.example.mapper.PostMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * ==============================
 * 评论业务层
 * ==============================
 *
 * 【楼中楼说明】
 * 评论通过 parentId 形成树形结构。后端返回平铺列表，
 * 前端根据 parentId 构建树并递归渲染。
 *
 * 【级联删除】
 * 删除父评论时递归删除所有子回复，然后重算帖子的评论数。
 */
@Service
public class CommentService {

    @Resource
    private CommentMapper commentMapper;
    @Resource
    private PostMapper postMapper;
    @Resource
    private RabbitTemplate rabbitTemplate;
    /**
     * 添加评论（支持楼中楼：parentId 非空时为回复）
     */
    public void add(Comment comment) {
        comment.setTime(DateUtil.formatDateTime(new Date()));
        commentMapper.insert(comment);
        // 无论是顶级评论还是回复，都计入帖子评论数
        //postMapper.incrementCommentCount(comment.getPostId());
        rabbitTemplate.convertAndSend(RabbitMQConfig.COMMENT_QUEUE, comment.getPostId());

    }

    /**
     * 按 ID 查询单条评论
     */
    public Comment selectById(Integer id) {
        return commentMapper.selectById(id);
    }

    /**
     * 删除评论（级联删除所有子回复）
     */
    public void deleteById(Integer id) {
        Comment comment = commentMapper.selectById(id);
        if (comment == null) return;

        // 递归删除子回复
        deleteChildren(id);

        // 删除自身
        commentMapper.deleteById(id);

        // 重算帖子评论数
        postMapper.recalcCommentCount(comment.getPostId());
    }

    /**
     * 递归删除子回复
     */
    private void deleteChildren(Integer parentId) {
        List<Comment> children = commentMapper.selectByParentId(parentId);
        for (Comment child : children) {
            deleteChildren(child.getId());
            commentMapper.deleteById(child.getId());
        }
    }

    /**
     * 查询帖子的所有评论（平铺列表）
     */
    public List<Comment> selectByPostId(Integer postId) {
        return commentMapper.selectByPostId(postId);
    }

    /**
     * 管理员：按条件分页查询评论
     */
    public PageInfo<Comment> selectPage(String content, Integer postId, Integer userId,
                                         Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Comment> list = commentMapper.selectByCondition(content, postId, userId);
        return PageInfo.of(list);
    }
}
