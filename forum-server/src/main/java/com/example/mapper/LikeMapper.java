package com.example.mapper;

import com.example.entity.Like;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface LikeMapper {

    int insert(Like like);

    @Delete("delete from like_record where post_id = #{postId} and user_id = #{userId}")
    int deleteByPostIdAndUserId(Integer postId, Integer userId);

    @Select("select * from like_record where post_id = #{postId}")
    List<Like> selectByPostId(Integer postId);

    @Select("select * from like_record where post_id = #{postId} and user_id = #{userId}")
    Like selectByPostIdAndUserId(Integer postId, Integer userId);

    @Select("select post_id from like_record where user_id = #{userId} order by id desc")
    List<Integer> selectPostIdsByUserId(Integer userId);
}
