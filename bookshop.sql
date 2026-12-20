/*
 ==================================================================================
  个人书店网站 —— 数据库建表脚本（最新版）
 ==================================================================================
  项目：bookShop（校招考核项目）
  技术栈：Spring Boot 3.2.5 + MyBatis 3.0.3 + MySQL 8 + JDK 17
  数据库：bookshop        字符集：utf8mb4 / utf8mb4_general_ci
  版本：v2.0（2026-11-29）

  与最初版（v1.0）的差异：
    1. books 表新增 status 字段（1 上架 / 0 下架），对应管理端"下架 / 逻辑删除"功能；
    2. users.password 长度放宽到 255（BCrypt 密文固定 60 位，留余量）；
    3. favorites 增加 (user_id, book_id) 唯一约束，从数据库层杜绝重复收藏；
    4. orders.status 注释与前端状态文案对齐（0 待付款 / 1 已付款 / 2 已发货 / 3 已完成 / 4 已取消）；
    5. 补充索引、示例分类与示例图书，并给出创建管理员的标准做法。

  执行方式：在 Navicat / Beekeeper / 命令行中整体执行本脚本（脚本会先 DROP 再建，清空原有数据）。
  注意：生产库请勿直接执行 DROP 部分，否则会丢数据。
 ==================================================================================
*/

USE bookshop;

/* ------------------------------------------------------------------------------
   一、清理旧表
   顺序必须是"先子表、后父表"：子表引用父表的外键，父表先删会因外键约束失败。
   ------------------------------------------------------------------------------ */
DROP TABLE IF EXISTS order_item;   -- 引用 orders、books
DROP TABLE IF EXISTS comments;     -- 引用 users、books
DROP TABLE IF EXISTS favorites;    -- 引用 users、books
DROP TABLE IF EXISTS orders;       -- 引用 users
DROP TABLE IF EXISTS books;        -- 引用 users、category
DROP TABLE IF EXISTS category;
DROP TABLE IF EXISTS users;        -- 无外键依赖，最后删


/* ------------------------------------------------------------------------------
   二、建表
   7 张表：users / category / books / favorites / comments / orders / order_item
   ------------------------------------------------------------------------------ */

/* 1. 用户表
   role 是权限的唯一依据：0 普通用户、1 管理员（isAdmin 判断查的就是它）。
   password 存 BCrypt 密文（形如 $2a$10$...），绝不存明文。 */
CREATE TABLE users (
    id            INT PRIMARY KEY AUTO_INCREMENT,
    username      VARCHAR(50)  NOT NULL UNIQUE      COMMENT '登录名，唯一',
    password      VARCHAR(255) NOT NULL             COMMENT 'BCrypt 密文，不是明文',
    nickname      VARCHAR(50)                       COMMENT '昵称，展示用',
    avatar        VARCHAR(255)                      COMMENT '头像路径，如 /upload/avatar/xxx.jpg',
    role          INT DEFAULT 0                     COMMENT '角色：0普通用户，1管理员',
    created_time  DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';


/* 2. 分类表
   图书分类（文学/科技/小说...）。独立成表而不是在 books 里存字符串，
   是为了筛选时能按 category_id 精确过滤，也便于统一改名。 */
CREATE TABLE category (
    id    INT PRIMARY KEY AUTO_INCREMENT,
    name  VARCHAR(50) NOT NULL  COMMENT '分类名称'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书分类表';


/* 3. 图书表
   status 含义：1 上架（列表可见、可下单）、0 下架（列表不显示，但历史订单仍能引用）。
   "删除图书"接口最终走的也是 status=0，即逻辑删除——因为 book 被订单明细引用，
   物理删除会破坏历史订单数据，且触发外键报错。
   like_count / comment_count 是冗余统计字段，写入收藏/评论时同步 +1，列表页少一次 count 查询。 */
CREATE TABLE books (
    id             INT PRIMARY KEY AUTO_INCREMENT,
    title          VARCHAR(255)  NOT NULL           COMMENT '书名',
    description    TEXT                             COMMENT '简介',
    price          DECIMAL(10,2) NOT NULL           COMMENT '现价；下单时会把当时价格写进 order_item',
    seller_id      INT                              COMMENT '发布者(商家)ID，可空',
    stock          INT DEFAULT 0                    COMMENT '库存；扣减 SQL 带 stock>=count 条件防超卖',
    author         VARCHAR(255)                     COMMENT '作者',
    category_id    INT                              COMMENT '分类ID',
    like_count     INT DEFAULT 0                    COMMENT '收藏数(冗余统计)',
    comment_count  INT DEFAULT 0                    COMMENT '评论数(冗余统计)',
    status         INT DEFAULT 1                    COMMENT '状态：1上架，0下架(逻辑删除)',
    created_time   DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time   DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间，修改时自动刷新',
    CONSTRAINT fk_books_seller   FOREIGN KEY (seller_id)   REFERENCES users(id),
    CONSTRAINT fk_books_category FOREIGN KEY (category_id) REFERENCES category(id),
    INDEX idx_category (category_id),   -- 分类筛选
    INDEX idx_seller   (seller_id),     -- 按商家查书
    INDEX idx_status   (status)         -- 列表固定带 status=1 条件
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书表';


/* 4. 订单主表
   只存"这一单是谁下的、总共多少钱、什么状态"，
   具体买了哪几本书、各几件、当时什么价，全部放 order_item。
   拆表原因：一单可买多本，单表就得拼字符串，无法扩展也拿不到结构化数据。 */
CREATE TABLE orders (
    id           INT PRIMARY KEY AUTO_INCREMENT,
    user_id      INT NOT NULL                       COMMENT '买家ID，从 token 解析，不接受前端传',
    total_price  DECIMAL(10,2) NOT NULL             COMMENT '订单总价=明细 price*count 之和',
    status       INT DEFAULT 0                      COMMENT '0待付款,1已付款,2已发货,3已完成,4已取消',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP  COMMENT '下单时间',
    CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_orders_user (user_id)                 -- "我的订单"按 user_id 查
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单主表';


/* 5. 订单明细表
   price 是"下单瞬间的单价快照"：书价以后调整，历史订单金额依然准确，
   这是电商系统的通用做法，也是答辩常问的一个点。
   count 是购买数量，用 count 而不用 amount 是为了和业务语义一致（件数，不是金额）。 */
CREATE TABLE order_item (
    id        INT PRIMARY KEY AUTO_INCREMENT,
    order_id  INT NOT NULL                          COMMENT '所属订单ID',
    book_id   INT NOT NULL                          COMMENT '图书ID',
    count     INT NOT NULL                          COMMENT '购买数量',
    price     DECIMAL(10,2) NOT NULL                COMMENT '下单时单价(价格快照)',
    CONSTRAINT fk_item_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    CONSTRAINT fk_item_book  FOREIGN KEY (book_id)  REFERENCES books(id),
    INDEX idx_item_order (order_id)                 -- 按订单查明细
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';


/* 6. 收藏表
   (user_id, book_id) 加唯一约束：同一用户对同一本书只能有一条记录。
   代码里已经有查重逻辑，数据库再加约束是"双保险"——即使并发下代码漏判，DB 也会拒绝重复插入。 */
CREATE TABLE favorites (
    id            INT PRIMARY KEY AUTO_INCREMENT,
    user_id       INT NOT NULL                      COMMENT '收藏人',
    book_id       INT NOT NULL                      COMMENT '被收藏的书',
    created_time  DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    UNIQUE KEY uk_fav (user_id, book_id)            COMMENT '防重复收藏',
    CONSTRAINT fk_fav_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_fav_book FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';


/* 7. 评论表
   content 用 TEXT 不用 VARCHAR(500)：评论可能较长，TEXT 不占行内空间。
   删除用户/图书时级联删评论，避免留下孤儿数据。 */
CREATE TABLE comments (
    id            INT PRIMARY KEY AUTO_INCREMENT,
    user_id       INT NOT NULL                      COMMENT '评论人',
    book_id       INT NOT NULL                      COMMENT '被评论的书',
    content       TEXT NOT NULL                     COMMENT '评论内容',
    created_time  DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
    CONSTRAINT fk_comment_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_comment_book FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE,
    INDEX idx_comment_book (book_id)                -- 按书查评论
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';


/* ------------------------------------------------------------------------------
   三、初始化数据
   ------------------------------------------------------------------------------ */

/* 1) 分类 */
INSERT INTO category (name) VALUES
    ('文学'),
    ('科技'),
    ('教育'),
    ('小说');

/* 2) 示例图书（seller_id 为 NULL，表示系统预置；正式发布的书才绑定商家）
   注意：status=1 才会出现在列表页 */
INSERT INTO books (title, author, description, price, stock, category_id, status) VALUES
    ('Java编程思想', 'Bruce Eckel', 'Java 领域的经典入门到进阶读物。', 108.00, 20, 2, 1),
    ('深入理解Java虚拟机', '周志明', 'JVM 内存模型、垃圾回收与性能调优必读。', 99.00, 15, 2, 1),
    ('Spring实战', 'Craig Walls', 'Spring Boot 实战入门，适合做课程项目时对照阅读。', 79.00, 12, 2, 1),
    ('MySQL必知必会', 'Ben Forta', 'SQL 语法与查询优化基础。', 45.00, 30, 2, 1),
    ('活着', '余华', '一个人和他命运之间的友情。', 39.00, 25, 4, 1),
    ('百年孤独', '马尔克斯', '魔幻现实主义代表作。', 55.00, 18, 1, 1),
    ('明朝那些事儿', '当年明月', '用通俗笔法写明朝三百年。', 128.00, 10, 1, 1),
    ('高等代数', '北京大学数学系', '线性代数与多项式理论教材。', 68.00, 8, 3, 1);

/* 3) 管理员账号：不要手写明文密码！
   步骤如下（推荐，和项目里 BCrypt 逻辑一致）：
     ① 启动后端，调 POST /api/user/register 注册一个账号，例如 username=boss / password=123456；
     ② 在数据库里把它的角色改成管理员：
          UPDATE users SET role = 1 WHERE username = 'boss';
     ③ 用 boss 登录，拿到的 token 即可调用 /api/book/admin/* 管理端接口。

   如果你坚持要 SQL 直接插入，必须插入真实的 BCrypt 密文（$2a$10$ 开头，60 位），
   明文 123456 是登不进去的：
         INSERT INTO users (username, password, nickname, role)
         VALUES ('boss', '把这里换成你的BCrypt密文', '管理员', 1);
*/


/* ------------------------------------------------------------------------------
   四、自检（执行完跑一下，确认结构正确）
   ------------------------------------------------------------------------------ */

-- ① 七张表是否都在
SELECT TABLE_NAME, TABLE_COMMENT
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = 'bookshop'
ORDER BY TABLE_NAME;

-- ② 外键关系是否正确（应能看到 9 条外键）
SELECT TABLE_NAME, CONSTRAINT_NAME, REFERENCED_TABLE_NAME
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'bookshop' AND REFERENCED_TABLE_NAME IS NOT NULL;

-- ③ books 是否已有 status 字段（应该有，默认值 1）
SHOW COLUMNS FROM books LIKE 'status';

-- ④ 示例数据是否写入
SELECT id, title, price, stock, status FROM books;


/* ------------------------------------------------------------------------------
   五、答辩/联调常用 SQL（备查，不用执行）
   ------------------------------------------------------------------------------ */

-- 查看所有订单及归属（测越权校验时，先确认订单号属于谁）
-- SELECT id, user_id, total_price, status, created_time FROM orders ORDER BY id;

-- 查某人的订单
-- SELECT * FROM orders WHERE user_id = 3 ORDER BY created_time DESC;

-- 查看某单的明细（联表带书名）
-- SELECT oi.order_id, b.title, oi.count, oi.price
--   FROM order_item oi LEFT JOIN books b ON oi.book_id = b.id
--  WHERE oi.order_id = 2;

-- 把某个账号提升为管理员 / 降级
-- UPDATE users SET role = 1 WHERE username = 'boss';
-- UPDATE users SET role = 0 WHERE username = 'boss';

-- 下架一本书（等价于"逻辑删除"）
-- UPDATE books SET status = 0 WHERE id = 3;

-- 补库存（测试超卖演示后恢复数据）
-- UPDATE books SET stock = 20 WHERE id = 1;

-- 清理测试订单（先删明细再删主表，注意外键顺序）
-- DELETE FROM order_item WHERE order_id = 5;
-- DELETE FROM orders WHERE id = 5;

-- 确认库里的密码确实是 BCrypt 密文（应以 $2a$ 开头，不能是 123456 明文）
-- SELECT id, username, LEFT(password, 7) AS pwd_prefix, role FROM users;
