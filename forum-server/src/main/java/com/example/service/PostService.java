package com.example.service;

import com.example.entity.Post;
import com.example.mapper.PostMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * ==============================
 * 帖子业务层
 * ==============================
 *
 * 【分层说明】
 * Service 是业务逻辑层，位于 Controller 和 Mapper 之间。
 * Controller 只负责接收参数和返回结果，真正的业务逻辑写在 Service 里。
 *
 * 【@Service 注解】
 * 将本类声明为 Spring 管理的 Bean，配合 @Resource 可以实现依赖注入。
 *
 * 【@Resource 注解】
 * 按名称注入 Mapper Bean，等价于 @Autowired（但 @Resource 是JDK标准，@Autowired 是Spring特有）
 *
 * 【PageHelper 分页原理】
 * PageHelper.startPage(pageNum, pageSize) 会在当前线程绑定分页参数，
 * 紧跟着的 SQL 查询会被自动改写为分页查询（自动加 LIMIT 子句）。
 * PageInfo.of(list) 将查询结果包装成分页对象，包含 total(总数)、pages(总页数)等信息。
 */
@Service
public class PostService {

    @Resource
    private PostMapper postMapper;

    /**
     * 发布帖子——设置初始值
     */
    public void add(Post post) {
        post.setViewCount(0);      // 初始浏览量为0
        post.setLikeCount(0);      // 初始点赞数为0
        post.setCommentCount(0);   // 初始评论数为0
        post.setIsTop(0);          // 默认不置顶
        post.setStatus("APPROVED"); // 默认审核通过（课设简化，不做审核流程）
        postMapper.insert(post);
    }

    public void updateById(Post post) {
        postMapper.updateById(post);
    }

    public void deleteById(Integer id) {
        postMapper.deleteById(id);
    }

    public Post selectById(Integer id) {
        return postMapper.selectById(id);
    }

    /**
     * 动态查询——支持按标题模糊搜索+按分类筛选+按用户筛选
     * 查询条件由 Post 对象的非空字段动态决定（参考 PostMapper.xml 的 <where> 动态SQL）
     */
    public List<Post> selectAll(Post post) {
        return postMapper.selectAll(post);
    }

    /**
     * 分页查询——对 selectAll 的结果进行分页包装
     */
    public PageInfo<Post> selectPage(Post post, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Post> list = postMapper.selectAll(post);
        return PageInfo.of(list);
    }

    /**
     * 浏览量+1（每次查看帖子详情时调用）
     * 使用 @Update 注解直接写SQL，避免先查后改两次数据库操作
     */
    public void updateView(Integer id) {
        postMapper.updateViewCount(id);
    }

    /**
     * 热门帖子——按浏览量降序取前10条
     */
    public List<Post> selectHot() {
        return postMapper.selectHot();
    }

    /**
     * 切换置顶状态——1变0，0变1
     */
    public void toggleTop(Integer id) {
        Post post = postMapper.selectById(id);
        post.setIsTop(post.getIsTop() == 1 ? 0 : 1);
        postMapper.updateById(post);
    }

    /**
     * 批量删除
     */
    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            postMapper.deleteById(id);
        }
    }

    /**
     * 查询用户点赞过的帖子（分页）
     */
    public PageInfo<Post> selectLikedPage(Integer userId, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Post> list = postMapper.selectLikedByUserId(userId);
        return PageInfo.of(list);
    }
}
