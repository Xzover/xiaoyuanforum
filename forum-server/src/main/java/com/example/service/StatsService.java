package com.example.service;

import com.example.entity.Category;
import com.example.mapper.CategoryMapper;
import com.example.mapper.CommentMapper;
import com.example.mapper.PostMapper;
import com.example.mapper.UserMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 论坛统计服务
 */
@Service
public class StatsService {

    @Resource
    private UserMapper userMapper;
    @Resource
    private PostMapper postMapper;
    @Resource
    private CommentMapper commentMapper;
    @Resource
    private CategoryMapper categoryMapper;

    /**
     * 获取全局统计概览
     */
    public Map<String, Object> getOverview() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalUsers", userMapper.count());
        stats.put("totalPosts", postMapper.count());
        stats.put("totalComments", commentMapper.count());

        // 各分类帖子数
        List<Map<String, Object>> categoryStats = new ArrayList<>();
        List<Category> categories = categoryMapper.selectAll(null);
        for (Category cat : categories) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("categoryId", cat.getId());
            item.put("categoryName", cat.getName());
            item.put("postCount", postMapper.countByCategoryId(cat.getId()));
            categoryStats.add(item);
        }
        stats.put("categoryStats", categoryStats);

        return stats;
    }
}
