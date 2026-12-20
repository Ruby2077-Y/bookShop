# 个人书店网站 · README

一个基于 Spring Boot + MyBatis + MySQL 的小型书店系统。功能：注册登录、图书浏览搜索、收藏、评论、下单、个人中心，管理员可管理图书。

前端是单文件 `index.html`（Vue3 + axios，放 `static/` 下，同源部署无跨域），**本 README 主要写后端**。

---

## 一、技术栈

| 项 | 选型 |
| --- | --- |
| JDK | 17 |
| 框架 | Spring Boot 3.2.5 |
| 持久层 | MyBatis（spring-boot-starter）3.0.3 |
| 数据库 | MySQL 8，库名 `bookshop` |
| 密码加密 | spring-security-crypto（只用了 BCryptPasswordEncoder） |
| 构建 | Maven |

没有引入整套 Spring Security，只引了 `spring-security-crypto` 这一个工具包拿 BCrypt。鉴权是自己写的 Token 拦截器，逻辑简单、讲得清。

---

## 二、后端目录

```
com.example.bookshop
├── BookShopApplication   启动类（@SpringBootApplication + @MapperScan）
├── controller            5 个 Controller
├── service / impl        业务接口与实现（事务、权限判断在这一层）
├── mapper                6 个 Mapper 接口
├── entity                7 个实体，和表一一对应
└── common                Result / TokenStore / AuthInterceptor
                          / WebMvcConfig / GlobalExceptionHandler

resources
├── application.yml       数据源 + MyBatis 配置
├── mapper/*.xml          6 个映射文件
└── static/index.html     前端
```

**分层原则**：Controller 不写业务，Service 不写 SQL，Mapper 不写逻辑。

- Controller：接参数、从 request 取当前用户 id、返回 `Result`
- Service：业务规则、权限校验、`@Transactional`
- Mapper：只做 SQL 映射

---

## 三、跑起来

1. 建库 `bookshop`（字符集 `utf8mb4`），执行 `bookshop.sql`
2. 改 `application.yml` 里的数据库账号密码
3. 运行 `BookShopApplication`，端口 8080
4. 浏览器打开 `http://localhost:8080/index.html`（**必须走 8080**，直接双击 html 会因相对路径全部 404）
5. 管理员账号：注册后执行 `UPDATE users SET role = 1 WHERE username = '你的用户名';`

---

## 四、数据库（7 张表）

| 表 | 作用 | 关键字段 |
| --- | --- | --- |
| `users` | 用户 | username 唯一、password（BCrypt）、role（0 普通 / 1 管理员） |
| `books` | 图书 | title、price、stock、category_id、seller_id、status |
| `category` | 分类 | name |
| `favorites` | 收藏 | user_id、book_id |
| `comments` | 评论 | user_id、book_id、content |
| `orders` | 订单主表 | user_id、total_price、status |
| `order_item` | 订单明细 | order_id、book_id、count、price |

关系：用户是中心，图书是商品，收藏和评论是用户对书的关联，订单是"一次购买行为"，明细才是"买了什么、几件、当时多少钱"。

### 三个设计决定

**① 订单为什么拆两张表**
一次下单可以买多本书。只建一张表就得用逗号拼书名，拿不到结构化数据。拆开后主表记"谁下的、总价多少"，明细记"每本书几件"，符合第一范式。

**② `order_item.price` 为什么冗余存一份**
这是价格快照。书价会变，明细只存 book_id 的话，三个月后回看历史订单，金额会按现价算，对不上。存下单那一刻的单价，历史订单永远准确。

**③ `books.status` 干什么用**
1 上架、0 下架。列表查询里加 `AND b.status = 1` 过滤。下架只改一个字段，不动数据。

---

## 五、后端关键实现（重点）

### 5.1 Token 鉴权

```
登录成功 → UUID 生成 token → 存 ConcurrentHashMap<token, userId> → 返回前端
后续请求 → Header 带 token → AuthInterceptor 拦截 → 校验通过则
         request.setAttribute("userId", userId) → Controller 直接取
```

几个要点：

- **拦截器统一处理**，Controller 里不出现任何 token 代码
- **白名单**：`/api/user/register`、`/api/user/login`、`/api/book/list`、`/api/book/*`
  注意 `/api/book/*` 只匹配一层，**不会误放行 `/api/book/admin/add`**
- **注销就是 `map.remove(token)`**，立刻失效。这也是不用 JWT 的原因——JWT 签发后无法作废
- **放内存的边界**：单机考核项目够用。生产环境应换 Redis 并加过期时间

### 5.2 统一响应 + 全局异常

所有接口返回 `{code, message, data}`，业务码只有三个：

| code | 含义 |
| --- | --- |
| 200 | 成功 |
| 401 | 未登录 / token 失效 |
| 500 | 业务异常，message 是具体原因 |

`@RestControllerAdvice` 把异常统一转成 `{code:500, message:"无权查看该订单"}`。不加的话，前端拿到的是 Spring 默认错误体，解析不了，只能显示"500"。

### 5.3 下单：事务 + 防超卖

`createOrder` 四步：

1. 校验并计算总价
2. 插入 `orders`，`useGeneratedKeys` 回填订单 id
3. 逐条插入 `order_item`，带上回填的 orderId
4. 逐条扣库存

`@Transactional` 保证四步"要么全成功、要么全回滚"。第三步抛异常，前两步一起撤销，不会留下"有订单没明细"的脏数据。

**防超卖的关键 SQL**：

```xml
UPDATE books
SET stock = stock - #{count}
WHERE id = #{bookId} AND stock >= #{count}
```

判断和扣减写在同一条语句里，影响行数为 0 就是库存不足。比"先查库存、再判断、再扣"少一个并发窗口。

### 5.4 越权校验

```java
Order order = orderMapper.getOrderById(orderId);
if (order == null) throw new RuntimeException("订单不存在");
if (!order.getUserId().equals(userId)) throw new RuntimeException("无权查看该订单");
```

`orderId` 来自前端没问题，**`userId` 必须来自 token**。如果 userId 也从请求参数传，用户改个数字就能翻别人的订单。

同理，管理端接口全部从 token 取用户再校验 `role == 1`，不接收前端传来的 adminId。

### 5.5 动态 SQL

图书列表用 `<where>` + `<if>` 拼条件和搜索词，参数为空就整段不拼：

```xml
<if test="title != null and title != ''">
    AND b.title LIKE CONCAT('%', #{title}, '%')
</if>
<if test="categoryId != null">
    AND b.category_id = #{categoryId}
</if>
```

两个易错点：

- 模糊搜索必须写 `CONCAT('%', #{title}, '%')`，写成 `'%#{title}%'` 的话 `#{}` 不生效，变成查字面量
- `categoryId` 是 Integer，只能判 `!= null`，不能判 `!= ''`（Integer 和空串比较恒为真）

### 5.6 逻辑删除

`books` 被 `favorites`、`comments`、`order_item` 三张表外键引用，物理删一本被引用的书会直接报：

```
Cannot delete or update a parent row: a foreign key constraint fails
```

所以"删除图书"实际走 `status = 0`。理由：书被订单买过，物理删会让历史订单指向一本不存在的书，破坏数据完整性。

---

## 六、接口清单

统一前缀 `http://localhost:8080`。除登录注册和图书查询，其余接口都要在 **Header** 带 `token`。

**用户**

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/user/register` | 注册，密码 BCrypt 入库 |
| POST | `/api/user/login` | 登录，返回 token / id / role |
| POST | `/api/user/logout` | 退出，移除 token |
| GET | `/api/user/profile` | 个人资料 |
| PUT | `/api/user/profile` | 改昵称 / 头像 |
| POST | `/api/user/avatar` | 上传头像（form-data，字段名 file） |

**图书**

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/book/list` | 列表，支持 title 模糊 + categoryId 筛选 |
| GET | `/api/book/{id}` | 详情，联表带出作者和分类名 |

**图书管理（需 role=1）**

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/book/admin/add` | 新增 |
| PUT | `/api/book/admin/update` | 修改 |
| PUT | `/api/book/admin/offShelf` | 下架 |
| DELETE | `/api/book/admin/delete` | 删除 |

**收藏**

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/favourite/add` | 收藏 |
| GET | `/api/favourite/list` | 我的收藏 |
| GET | `/api/favourite/check` | 是否已收藏 |
| DELETE | `/api/favourite/remove` | 取消收藏 |

**评论**

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/comment/add` | 发表 |
| GET | `/api/comment/list` | 某本书的评论 |
| DELETE | `/api/comment/remove` | 删除 |

**订单**

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/order/add` | 提交，body 为 `{"items":[{"bookId":1,"count":2}]}` |
| GET | `/api/order/list` | 我的订单 |
| GET | `/api/order/detail` | 订单详情，含归属校验 |

---

## 七、踩过的坑

**前后端字段名不一致**：前端发 `{"items":[...]}`，后端 `body.get("orders")`，接口返回 500「下单商品不能为空」，但前端代码看着完全正确。最后是在浏览器控制台手动发一次请求才定位到。

教训：接口字段名要先定死，前后端严格对齐。改完一处必须检查另一处。

---

## 八、已知不足

| 项 | 现状 | 打算怎么改 |
| --- | --- | --- |
| Token | 内存存储，重启失效，无过期 | 换 Redis + 30 分钟过期 |
| 分页 | 全量返回 | 加 LIMIT 和页码参数，返回 total |
| 购物车 | 没有，直接下单 | 加 cart 表，勾选后批量下单 |
| 订单状态 | 只有 0 | 扩展待付 / 已付 / 已发货 / 已完成 |
| 下单校验 | `count` 没校验正数；`bookId` 为 null 会 NPE；同一本书传两次不合并 | 加参数校验和去重 |
| 401 响应 | 拦截器里手写 JSON，没 setStatus(401) | 补上 setStatus，语义更规范 |

---

## 九、配套文件

- `bookshop.sql` — 建库建表脚本，含示例数据和自检 SQL
- `index.html` — 前端单文件（放在 `src/main/resources/static/`）
