package com.example.mapper;

import com.example.entity.Category;

import java.util.List;

public interface CategoryMapper {

    int insert(Category category);

    int updateById(Category category);

    int deleteById(Integer id);

    Category selectById(Integer id);

    List<Category> selectAll(Category category);
}
