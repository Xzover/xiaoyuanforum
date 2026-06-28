-- ============================================
-- 校园论坛系统 数据库建表脚本
-- 数据库名: forum
-- 字符集: utf8mb4
-- ============================================

CREATE DATABASE IF NOT EXISTS `forum` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `forum`;

-- ============================================
-- 1. 管理员表
-- ============================================
DROP TABLE IF EXISTS `admin`;
CREATE TABLE `admin` (
    `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码',
    `name` VARCHAR(50) DEFAULT NULL COMMENT '姓名/昵称',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `role` VARCHAR(20) DEFAULT 'ADMIN' COMMENT '角色',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员表';

-- 默认管理员: admin / admin123
INSERT INTO `admin` (`username`, `password`, `name`, `role`) VALUES ('admin', 'admin123', '系统管理员', 'ADMIN');

-- ============================================
-- 2. 用户表
-- ============================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码',
    `name` VARCHAR(50) DEFAULT NULL COMMENT '姓名/昵称',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `role` VARCHAR(20) DEFAULT 'USER' COMMENT '角色',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 测试用户
INSERT INTO `user` (`username`, `password`, `name`, `role`) VALUES ('user1', '123456', '测试用户', 'USER');

-- ============================================
-- 3. 板块分类表
-- ============================================
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
    `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `name` VARCHAR(50) NOT NULL COMMENT '板块名称',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '板块描述',
    `sort_order` INT DEFAULT 0 COMMENT '排序序号'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='板块分类表';

-- 默认板块
INSERT INTO `category` (`name`, `description`, `sort_order`) VALUES
('学习交流', '课程学习、考试经验、学术讨论', 1),
('校园生活', '校园趣事、社团活动、生活求助', 2),
('二手交易', '闲置物品买卖、求购信息', 3),
('技术分享', '编程技术、项目经验、IT资讯', 4),
('就业考研', '招聘信息、考研经验、实习分享', 5);

-- ============================================
-- 4. 帖子表
-- ============================================
DROP TABLE IF EXISTS `post`;
CREATE TABLE `post` (
    `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `title` VARCHAR(200) NOT NULL COMMENT '帖子标题',
    `content` LONGTEXT COMMENT '帖子内容（富文本HTML）',
    `user_id` INT NOT NULL COMMENT '发布者ID',
    `user_name` VARCHAR(50) DEFAULT NULL COMMENT '发布者昵称',
    `category_id` INT DEFAULT NULL COMMENT '所属板块ID',
    `category_name` VARCHAR(50) DEFAULT NULL COMMENT '所属板块名称',
    `cover` VARCHAR(255) DEFAULT NULL COMMENT '封面图片',
    `tags` VARCHAR(255) DEFAULT NULL COMMENT '标签（逗号分隔）',
    `view_count` INT DEFAULT 0 COMMENT '浏览量',
    `like_count` INT DEFAULT 0 COMMENT '点赞数',
    `comment_count` INT DEFAULT 0 COMMENT '评论数',
    `is_top` TINYINT DEFAULT 0 COMMENT '是否置顶 0否 1是',
    `status` VARCHAR(20) DEFAULT 'APPROVED' COMMENT '状态: APPROVED-已通过, PENDING-待审核',
    `time` VARCHAR(50) DEFAULT NULL COMMENT '发布时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子表';

-- ============================================
-- 5. 评论表
-- ============================================
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment` (
    `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `content` TEXT NOT NULL COMMENT '评论内容',
    `post_id` INT NOT NULL COMMENT '所属帖子ID',
    `user_id` INT NOT NULL COMMENT '评论者ID',
    `user_name` VARCHAR(50) DEFAULT NULL COMMENT '评论者昵称',
    `time` VARCHAR(50) DEFAULT NULL COMMENT '评论时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- ============================================
-- 6. 点赞记录表
-- ============================================
DROP TABLE IF EXISTS `like_record`;
CREATE TABLE `like_record` (
    `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `post_id` INT NOT NULL COMMENT '帖子ID',
    `user_id` INT NOT NULL COMMENT '用户ID',
    `time` VARCHAR(50) DEFAULT NULL COMMENT '点赞时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='点赞记录表';
-- ============================================
-- 数据库迁移脚本：楼中楼支持
-- 在 forum 数据库上执行
-- ============================================
USE `forum`;

ALTER TABLE `comment`
    ADD COLUMN `parent_id` INT DEFAULT NULL COMMENT '父评论ID（NULL=顶级评论）' AFTER `post_id`;

CREATE INDEX IF NOT EXISTS `idx_comment_parent` ON `comment` (`parent_id`);
-- ============================================
-- 论坛测试帖子数据
-- 在 forum.sql 执行之后，手动执行本文件插入样例数据
-- ============================================

USE `forum`;

-- 确保测试用户存在
INSERT IGNORE INTO `user` (`id`, `username`, `password`, `name`, `role`) VALUES
(1, 'user1', '123456', '测试用户', 'USER'),
(2, 'zhangsan', '123456', '张三', 'USER'),
(3, 'lisi', '123456', '李四', 'USER');

-- 清空已有测试帖子（避免重复）
DELETE FROM `like_record`;
DELETE FROM `comment`;
DELETE FROM `post`;

ALTER TABLE `post` AUTO_INCREMENT = 1;

-- ============================================
-- 帖子 1：技术分享 - 热门
-- ============================================
INSERT INTO `post` (`title`, `content`, `user_id`, `user_name`, `category_id`, `category_name`, `view_count`, `like_count`, `comment_count`, `is_top`, `status`, `time`) VALUES
    ('大一新生如何入门编程？分享我的学习路线',
     '<h2>写在前面</h2><p>大家好，我是计算机学院大二的学长。最近很多大一新生问我怎么入门编程，今天统一分享一下我的学习路线，希望对大家有帮助。</p><h3>第一阶段：打好基础（1-2个月）</h3><p>建议从 <strong>C语言</strong> 入门，因为C语言语法简洁，能让你理解内存、指针等底层概念。推荐翁恺老师的慕课，讲得非常细致。</p><blockquote>关键不是学完，而是每次学完一个知识点，一定要自己动手敲代码。光看不练等于白学。</blockquote><h3>第二阶段：面向对象（1个月）</h3><p>学完C后转 <strong>Java</strong> 或 <strong>Python</strong>，重点理解面向对象的三大特性：封装、继承、多态。可以做一些小项目，比如学生管理系统、图书借阅系统。</p><h3>第三阶段：数据结构与算法（持续）</h3><p>这是重中之重，也是面试必考的内容。推荐刷 <strong>LeetCode</strong>，从简单到中等，每天一道题。不要怕做不出来，看题解也是学习。</p><h3>推荐资源</h3><ul><li>B站：尚硅谷Java教程</li><li>书籍：《大话数据结构》《算法图解》</li><li>刷题：LeetCode中国站</li></ul><p>大家有什么问题可以在评论区交流，一起进步！💪</p>',
     1, '测试用户', 4, '技术分享', 1520, 38, 12, 1, 'APPROVED', '2026-06-10 15:30:00');

-- ============================================
-- 帖子 2：校园生活 - 热门
-- ============================================
INSERT INTO `post` (`title`, `content`, `user_id`, `user_name`, `category_id`, `category_name`, `view_count`, `like_count`, `comment_count`, `is_top`, `status`, `time`) VALUES
    ('学校周边美食探店合集！这几家店你一定要去',
     '<h2>吃货们集合！</h2><p>在学校待了一年多，把周边大大小小的店都吃了一遍，今天给大家总结几家性价比最高的。</p><h3>🥇 老王家黄焖鸡（人均18）</h3><p>位置：西门出去左转50米。推荐<strong>中辣黄焖鸡+米饭</strong>，鸡肉超级嫩，汤汁拌饭绝了。老板人也很好，经常给学生多加点配菜。</p><h3>🥈 阿强螺蛳粉（人均12）</h3><p>位置：小吃街中段。虽然闻着臭但吃着是真的香！推荐加酸笋加腐竹加卤蛋三件套。不能吃辣的点微辣就好。</p><h3>🥉 兰州拉面（人均10）</h3><p>位置：东门对面。牛肉面汤头浓郁，份量也足。冬天来一碗热腾腾的拉面太幸福了。</p><h3>避雷提示 ⚠️</h3><p>小吃街那家新开的网红奶茶店，均价25一杯还不好喝，不如蜜雪冰城4块钱的柠檬水实在。</p><p>大家还有什么好吃的推荐吗？欢迎补充！🍜</p>',
     2, '张三', 2, '校园生活', 980, 25, 8, 0, 'APPROVED', '2026-06-12 09:20:00');

-- ============================================
-- 帖子 3：学习交流 - 热门
-- ============================================
INSERT INTO `post` (`title`, `content`, `user_id`, `user_name`, `category_id`, `category_name`, `view_count`, `like_count`, `comment_count`, `is_top`, `status`, `time`) VALUES
    ('【期末复习】高等数学（上）重点题型总结+速成攻略',
     '<h2>紧急复习指南</h2><p>马上期末考试了，整理了一份高数（上）的核心考点和必会题型，适合突击复习的同学。</p><h3>第一章：函数与极限</h3><p><strong>必考：</strong>极限的四则运算、两个重要极限、等价无穷小替换。往年真题中考过不下5次求极限的计算题。</p><h3>第二章：导数与微分</h3><p><strong>必考：</strong>导数的定义式、复合函数求导、隐函数求导、参数方程求导。尤其是<strong>链式法则</strong>一定要熟练。</p><pre><code>例：求 y = sin(ln(x²+1)) 的导数
     解：y'' = cos(ln(x²+1)) · (1/(x²+1)) · 2x</code></pre><h3>第三章：微分中值定理</h3><p><strong>必考：</strong>罗尔定理、拉格朗日中值定理的应用证明题。这部分建议背几道经典例题的证明思路。</p><h3>第四章：不定积分</h3><p><strong>必考：</strong>凑微分法、分部积分法。记住以下口诀："<em>反对幂指三，谁后谁为u</em>"（分部积分选u的顺序：反三角函数→对数→幂函数→指数→三角）</p><h3>第五章：定积分</h3><p><strong>必考：</strong>定积分的换元法、分部积分法、变上限积分求导。</p><p>祝大家期末顺利，门门90+！📚</p>',
     1, '测试用户', 1, '学习交流', 860, 42, 15, 0, 'APPROVED', '2026-06-08 14:00:00');

-- ============================================
-- 帖子 4：二手交易
-- ============================================
INSERT INTO `post` (`title`, `content`, `user_id`, `user_name`, `category_id`, `category_name`, `view_count`, `like_count`, `comment_count`, `is_top`, `status`, `time`) VALUES
    ('大四学长清宿舍，出闲置：机械键盘/显示器/考研书',
     '<h2>甩卖清单</h2><p>马上就要离校了，东西太多带不走，便宜出给学弟学妹。所有东西都是自用的，成色都在9成新以上。</p><table><tr><th>物品</th><th>价格</th><th>成色</th><th>备注</th></tr><tr><td>IKBC C87 机械键盘（红轴）</td><td>¥80</td><td>9成新</td><td>用了半年，原价299</td></tr><tr><td>AOC 24寸显示器（1080P）</td><td>¥350</td><td>95新</td><td>带HDMI线，完美屏</td></tr><tr><td>《王道考研408》全套4本</td><td>¥50</td><td>8成新</td><td>有笔记但很工整</td></tr><tr><td>人体工学椅</td><td>¥120</td><td>9成新</td><td>坐着很舒服，需自取</td></tr><tr><td>罗技G304 无线鼠标</td><td>¥50</td><td>9成新</td><td>很省电，半年没换电池</td></tr></table><h3>交易方式</h3><ul><li>校内面交，可以来宿舍看实物</li><li>微信/支付宝付款</li><li>联系方式：微信 zhangxuezhang（备注"论坛二手"）</li></ul><p>多买多优惠，看上的直接加微信聊！😊</p>',
     3, '李四', 3, '二手交易', 420, 8, 5, 0, 'APPROVED', '2026-06-14 10:15:00');

-- ============================================
-- 帖子 5：就业考研
-- ============================================
INSERT INTO `post` (`title`, `content`, `user_id`, `user_name`, `category_id`, `category_name`, `view_count`, `like_count`, `comment_count`, `is_top`, `status`, `time`) VALUES
    ('2026秋招提前批经验分享：我是怎么拿到字节跳动offer的',
     '<h2>个人背景</h2><p>计算机学院大三，双非本科，GPA 3.5，有过一段中型互联网公司的实习经历，没有论文。今年秋招提前批拿到了 <strong>字节跳动后端开发</strong> 的offer。</p><h3>时间线</h3><ol><li><strong>5月中旬：</strong>投递简历（官网+牛客网+学长内推）</li><li><strong>5月底：</strong>在线笔试（算法3道+基础知识选择题）</li><li><strong>6月初：</strong>一面（技术面，1小时）</li><li><strong>6月中旬：</strong>二面（技术面+项目深挖，1.5小时）</li><li><strong>6月下旬：</strong>三面（主管面，偏综合素质）</li><li><strong>6月底：</strong>HR面 + 收到offer</li></ol><h3>笔试准备</h3><p><strong>算法题：</strong>LeetCode Hot 100 刷了两遍。面试考到的算法有：动态规划、二叉树遍历、链表反转、LRU缓存。题目不算难，但要注意<strong>时间复杂度和空间复杂度的分析</strong>。</p><p><strong>基础题：</strong>操作系统（进程线程、死锁、内存管理）、计算机网络（TCP三次握手、HTTP协议）、数据库（索引、事务隔离级别、SQL优化）。</p><h3>面试经验</h3><blockquote>面试官最看重的是<strong>项目经历</strong>，不是项目有多高大上，而是你能不能讲清楚：你做了什么？遇到什么困难？怎么解决的？</blockquote><p>我的项目就是学校课设+实习做的内部工具，但因为我把技术细节讲得很透彻，面试官反而很满意。</p><h3>一些建议</h3><ul><li>不要等秋招正式开始才准备，<strong>提前批就是最好的机会</strong></li><li>面经多看但不迷信，每家公司的风格不一样</li><li>被挂了不要气馁，我从5月开始投了20多家，前10家全挂，后面才慢慢有感觉</li></ul><p>大家有什么问题尽管留言，知无不言！</p>',
     1, '测试用户', 5, '就业考研', 720, 31, 10, 1, 'APPROVED', '2026-06-11 16:45:00');

-- ============================================
-- 帖子 6：校园生活
-- ============================================
INSERT INTO `post` (`title`, `content`, `user_id`, `user_name`, `category_id`, `category_name`, `view_count`, `like_count`, `comment_count`, `is_top`, `status`, `time`) VALUES
    ('学校图书馆抢座攻略+最佳自习位置推荐',
     '<h2>图书馆生存指南</h2><p>作为一个在图书馆泡了两年的老油条，分享一下各个楼层的真实情况。</p><h3>1F 自习大厅</h3><p>✅ <strong>优点：</strong>不用预约，早晨7点开门，座位多<br />❌ <strong>缺点：</strong>人来人往比较吵，中午有饭菜味飘过来<br />⭐ <strong>评分：</strong>3/5，适合小组讨论</p><h3>2F 阅览室</h3><p>✅ <strong>优点：</strong>安静！安静！安静！每个座位都有独立台灯和插座<br />❌ <strong>缺点：</strong>需要提前一天在APP上预约，考试周基本抢不到<br />⭐ <strong>评分：</strong>5/5，适合深度专注学习</p><h3>3F 电子阅览室</h3><p>✅ <strong>优点：</strong>有电脑可以用（虽然配置一般），免费打印复习资料<br />❌ <strong>缺点：</strong>键盘声音有点大，有同学在打游戏<br />⭐ <strong>评分：</strong>3.5/5，适合需要用电脑的时候</p><h3>4F 报刊区</h3><p>✅ <strong>优点：</strong>几乎没人，超级安静，沙发很舒服<br />❌ <strong>缺点：</strong>座位非常少（大概只有20个），空调温度很低<br />⭐ <strong>评分：</strong>4/5，适合一个人安静看书</p><h3>抢座小技巧</h3><ul><li>系统每天<strong>晚上10点</strong>开放次日预约，设个闹钟准时去抢</li><li>如果一个座位显示了"暂离"状态超过30分钟还没回来，大概率是放鸽子了，可以直接坐</li><li>靠墙的座位比靠走道的安静2倍</li></ul><p>大家还有没有其他自习好去处？逸夫楼的自习室怎么样？</p>',
     2, '张三', 2, '校园生活', 640, 18, 6, 0, 'APPROVED', '2026-06-13 11:30:00');

-- ============================================
-- 帖子 7：技术分享
-- ============================================
INSERT INTO `post` (`title`, `content`, `user_id`, `user_name`, `category_id`, `category_name`, `view_count`, `like_count`, `comment_count`, `is_top`, `status`, `time`) VALUES
    ('【实战】用Vue3+Spring Boot从零搭建个人博客系统，附源码',
     '<h2>项目介绍</h2><p>这学期做课设的时候搭建了一个个人博客系统，技术栈和咱们课程要求的差不多，分享出来供大家参考。</p><h3>技术栈</h3><table><tr><th>层级</th><th>技术</th></tr><tr><td>前端</td><td>Vue 3 + Element Plus + Vite + Axios</td></tr><tr><td>后端</td><td>Spring Boot 3 + MyBatis + JWT</td></tr><tr><td>数据库</td><td>MySQL 8 + Redis（缓存文章列表）</td></tr><tr><td>编辑器</td><td>wangEditor 富文本编辑器</td></tr></table><h3>核心功能</h3><ul><li>用户登录/注册（JWT认证）</li><li>文章的发布、编辑、删除（支持Markdown和富文本）</li><li>文章分类和标签管理</li><li>评论系统</li><li>文章浏览量统计</li><li>管理后台（用户管理、文章管理）</li></ul><h3>踩坑记录</h3><ol><li><strong>wangEditor上传图片：</strong>需要自定义上传方法，前端把图片base64转成File对象再上传到后端。后端用MultipartFile接收，保存到本地目录。</li><li><strong>JWT过期处理：</strong>前端Axios拦截401状态码，自动清除token跳转登录页。</li><li><strong>MyBatis分页：</strong>用的PageHelper插件，<code>PageHelper.startPage()</code>后面必须紧跟查询语句，中间不能有其他代码。</li><li><strong>跨域问题：</strong>后端写CorsConfig，但注意Spring Security和CORS同时使用时需要额外配置。</li></ol><h3>源码地址</h3><p>GitHub搜 "vue-spring-blog" 就能找到（作业还没交，先不放具体链接 😂）</p><p>有什么问题评论区问我，一起交流！</p>',
     3, '李四', 4, '技术分享', 390, 12, 4, 0, 'APPROVED', '2026-06-15 08:00:00');

-- ============================================
-- 帖子 8：学习交流
-- ============================================
INSERT INTO `post` (`title`, `content`, `user_id`, `user_name`, `category_id`, `category_name`, `view_count`, `like_count`, `comment_count`, `is_top`, `status`, `time`) VALUES
    ('英语四六级考前最后一周复习计划 | 这样准备稳过',
     '<h2>最后一周冲刺计划</h2><p>距离四六级考试还有一周了，给大家分享一个<strong>亲测有效的冲刺方案</strong>。按照这个计划每天花3-4小时，过线完全没问题。</p><h3>Day 1-2：听力专项突破</h3><p>听力是最容易短期提分的部分！</p><ul><li>每天精听2套真题（近3年的），先做题再对答案</li><li><strong>对完答案后不要直接过，反复听没听懂的部分，直到能听写下来</strong></li><li>利用碎片时间泛听VOA慢速英语、BBC 6 Minute English</li></ul><h3>Day 3-4：阅读理解</h3><ul><li>选词填空：先判断词性再选，不认识词也能蒙对一半</li><li>长篇匹配：先读选项划关键词，再快速扫读文章。不要逐句读！</li><li>仔细阅读：题目出题顺序和文章顺序一致，边读边做题</li></ul><h3>Day 5：翻译+写作</h3><p><strong>翻译：</strong>不会的词用同义词替换，保证句子通顺比用词高级更重要。<br /><strong>写作：</strong>背3个万能模板（议论文+书信+图表），背熟后套关键词就行。</p><h3>Day 6：全真模拟</h3><p>严格按考试时间（9:00-11:20）完整做一套真题，不查词不中断。目的不是看对错，是<strong>适应考试节奏</strong>。</p><h3>Day 7：复习总结</h3><p>看错题、回顾高频词汇、调整心态。不要熬夜，保证充足睡眠。</p><blockquote>四六级说实话不难，关键是方法要对。最后一周冲一把，你们都能过的！🎓</blockquote>',
     2, '张三', 1, '学习交流', 510, 20, 7, 0, 'APPROVED', '2026-06-14 20:00:00');

-- ============================================
-- 帖子 9：二手交易
-- ============================================
INSERT INTO `post` (`title`, `content`, `user_id`, `user_name`, `category_id`, `category_name`, `view_count`, `like_count`, `comment_count`, `is_top`, `status`, `time`) VALUES
    ('求购二手自行车一辆，预算200以内',
     '<h2>求购信息</h2><p>下学期要搬校区，宿舍离教学楼太远了（走路要25分钟😭），想收一辆二手自行车代步。</p><h3>要求</h3><ul><li>预算：<strong>200元以内</strong></li><li>类型：普通自行车、山地车都可以</li><li>车况：能正常骑行，刹车灵，轮胎不漏气</li><li>不要太锈就行</li></ul><h3>交易方式</h3><ul><li>校内当面交易</li><li>微信：lisi_campus（备注"出自行车"）</li></ul><p>有闲置自行车的学长学姐联系我呀！🚲</p>',
     3, '李四', 3, '二手交易', 180, 3, 2, 0, 'APPROVED', '2026-06-15 12:00:00');

-- ============================================
-- 帖子 10：就业考研
-- ============================================
INSERT INTO `post` (`title`, `content`, `user_id`, `user_name`, `category_id`, `category_name`, `view_count`, `like_count`, `comment_count`, `is_top`, `status`, `time`) VALUES
    ('考研还是就业？大二学生很迷茫，求过来人给点建议',
     '<h2>我的情况</h2><p>大二软件工程专业，学校是一所普通的一本。周围同学有的在准备考研，有的在学技术准备找工作，我自己两头都想抓，结果两头都没抓好。想听听学长学姐的真实看法。</p><h3>我的顾虑</h3><ol><li><strong>考研：</strong>感觉现在本科生太多了，读个研竞争力会更强。但我英语和数学基础一般，怕考不上浪费一年时间。</li><li><strong>就业：</strong>开发岗现在非常卷，大厂基本都要985/211，普通一本简历都过不了。但听说小厂和外包也挺好进的，先入行积累经验。</li></ol><h3>家里情况</h3><p>家里条件一般，供我读研没问题但也会有一定压力。爸妈说尊重我的选择。</p><p>说实话真的很迷茫，有没有已经走过这条路的学长学姐分享一下：<strong>你们当时怎么选的？现在后悔过吗？</strong></p>',
     1, '测试用户', 5, '就业考研', 350, 14, 9, 0, 'APPROVED', '2026-06-13 22:30:00');
