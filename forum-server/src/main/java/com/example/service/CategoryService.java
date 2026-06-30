package com.example.service;

import cn.hutool.core.util.ObjectUtil;
import com.example.common.enums.ResultCodeEnum;
import com.example.entity.Category;
import com.example.entity.Post;
import com.example.exception.CustomException;
import com.example.mapper.CategoryMapper;
import com.example.mapper.PostMapper;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import java.util.concurrent.TimeUnit;

import java.util.List;

@Service
public class CategoryService {

    @Resource
    private CategoryMapper categoryMapper;
    @Resource
    private PostMapper postMapper;
    @Resource
    private RedisTemplate<String ,Object> redisTemplate;

    public void add(Category category) {
        categoryMapper.insert(category);
        redisTemplate.delete("category:List");
    }

    public void updateById(Category category) {
        categoryMapper.updateById(category);
        redisTemplate.delete("category:List");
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
        redisTemplate.delete("category:List");
    }

    public List<Category> selectAll(Category category) {
        List<Category> categoryList = (List<Category>) redisTemplate.opsForValue().get("category:List");
        if (ObjectUtil.isNotEmpty(categoryList)) {
            return categoryList;
        }
        List<Category> c2 = categoryMapper.selectAll(category);
        redisTemplate.opsForValue().set("category:List", c2 ,30 , TimeUnit.MINUTES);

        return c2;
    }
}
