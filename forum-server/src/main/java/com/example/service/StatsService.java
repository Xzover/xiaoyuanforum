package com.example.service;

import com.example.entity.Category;
import com.example.mapper.CategoryMapper;
import com.example.mapper.CommentMapper;
import com.example.mapper.PostMapper;
import com.example.mapper.UserMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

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

    // ====== 新增：今日发帖计数（原子类，线程安全）======
    private final AtomicLong todayPostCount = new AtomicLong(0);

    public void incrementTodayPost() {
        todayPostCount.incrementAndGet();   // 发帖时调用这个
    }

    public Long getTodayPostCount() {
        return todayPostCount.get();        // 获取今日发帖数
    }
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
