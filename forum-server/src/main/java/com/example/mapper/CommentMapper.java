package com.example.mapper;

import com.example.entity.Comment;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CommentMapper {

    int insert(Comment comment);

    int deleteById(Integer id);

    Comment selectById(Integer id);

    /** 查询帖子的所有评论（平铺列表，按时间升序） */
    List<Comment> selectByPostId(Integer postId);

    /** 根据父评论ID查找子回复（用于级联删除） */
    @Select("select * from comment where parent_id = #{parentId}")
    List<Comment> selectByParentId(Integer parentId);

    /** 管理员：按条件分页查询评论 */
    List<Comment> selectByCondition(@Param("content") String content,
                                    @Param("postId") Integer postId,
                                    @Param("userId") Integer userId);

    /** 统计总数 */
    @Select("select count(*) from comment")
    int count();
}
