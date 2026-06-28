package com.example.service;

import cn.hutool.core.util.ObjectUtil;
import com.example.common.enums.ResultCodeEnum;
import com.example.entity.Category;
import com.example.entity.Post;
import com.example.exception.CustomException;
import com.example.mapper.CategoryMapper;
import com.example.mapper.PostMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    @Resource
    private CategoryMapper categoryMapper;
    @Resource
    private PostMapper postMapper;

    public void add(Category category) {
        categoryMapper.insert(category);
    }

    public void updateById(Category category) {
        categoryMapper.updateById(category);
    }

    public void deleteById(Integer id) {
        // 检查该板块下是否有帖子
        Post post = new Post();
        post.setCategoryId(id);
        List<Post> posts = postMapper.selectAll(post);
        if (ObjectUtil.isNotEmpty(posts)) {
            throw new CustomException(ResultCodeEnum.CATEGORY_HAS_POST_ERROR);
        }
        categoryMapper.deleteById(id);
    }

    public List<Category> selectAll(Category category) {
        return categoryMapper.selectAll(category);
    }
}
