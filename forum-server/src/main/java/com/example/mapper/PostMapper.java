package com.example.mapper;

import com.example.entity.Post;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface PostMapper {

    int insert(Post post);

    int updateById(Post post);

    int deleteById(Integer id);

    Post selectById(Integer id);

    List<Post> selectAll(Post post);

    @Update("update post set view_count = view_count + 1 where id = #{id}")
    void updateViewCount(Integer id);

    @Update("update post set like_count = like_count + 1 where id = #{id}")
    void incrementLikeCount(Integer id);

    @Update("update post set like_count = like_count - 1 where id = #{id} and like_count > 0")
    void decrementLikeCount(Integer id);

    @Update("update post set comment_count = comment_count + 1 where id = #{id}")
    void incrementCommentCount(Integer id);

    @Update("update post set comment_count = comment_count - 1 where id = #{id} and comment_count > 0")
    void decrementCommentCount(Integer id);

    @Select("select * from post order by view_count desc limit 10")
    List<Post> selectHot();

    List<Post> selectLikedByUserId(Integer userId);

    /** 重算帖子评论数（级联删除后同步） */
    @Update("update post set comment_count = (select count(*) from comment where post_id = #{id}) where id = #{id}")
    void recalcCommentCount(Integer id);

    /** 统计帖子总数 */
    @Select("select count(*) from post")
    int count();

    /** 统计某分类下帖子数 */
    @Select("select count(*) from post where category_id = #{categoryId}")
    int countByCategoryId(Integer categoryId);
}
