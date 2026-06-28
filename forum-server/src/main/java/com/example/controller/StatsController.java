package com.example.controller;

import com.example.common.Result;
import com.example.service.StatsService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 论坛统计接口（公开访问）
 */
@RestController
@RequestMapping("/stats")
public class StatsController {

    @Resource
    private StatsService statsService;

    /**
     * 获取论坛概览统计
     */
    @GetMapping("/overview")
    public Result overview() {
        return Result.success(statsService.getOverview());
    }
}
