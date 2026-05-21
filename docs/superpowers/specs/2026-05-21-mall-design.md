# Mall 商城项目设计文档

- 日期：2026-05-21
- 项目定位：学习/作品集级单店铺商城
- 角色：普通用户 / 管理员 / 运营
- 仓库：https://github.com/lzs-0921/mall.git

## 1. 技术栈

### 后端
- JDK 8
- Maven
- Spring Boot 2.7.x
- MyBatis-Plus 3.5.x
- MySQL 8（utf8mb4_0900_ai_ci）
- Redis 6+
- MinIO（对象存储）
- Sa-Token（鉴权）
- Knife4j（API 文档）
- Hibernate Validator（参数校验）
- Hutool（工具库）
- Lombok
- JUnit 5 + Mockito + AssertJ（关键 Service 单测）

### 前端
- Vue 3 + Vite + TypeScript
- Element Plus
- Pinia
- Vue Router 4
- Axios
- VueUse
- Sass

### 缺失栈选型决议
| 维度 | 决议 |
|------|------|
| 鉴权 | Sa-Token |
| 数据库/缓存 | MySQL 8 + Redis |
| 支付 | 模拟支付（无真实回调） |
| 文件存储 | MinIO |
| 项目结构 | 后端单模块 + 业务包拆分；前端两工程 |
| API 文档/异常 | Knife4j + 全局异常 + 统一 Result<T> |
| 工具库 | Hutool + Lombok + Hibernate Validator |
| 库存并发 | MySQL 乐观锁（version + 条件 update） |
| 超时关单 | Spring `@Scheduled` 定时任务 |
| 部署 | 本地开发（mvn / npm run dev） |
| 测试 | JUnit 5 + Mockito 关键 Service 单测，覆盖率 ≥70% |

## 2. 整体架构

```
┌────────────────────┐  ┌────────────────────┐
│ mall-portal-web    │  │ mall-admin-web     │
│ Vue3+Element Plus  │  │ Vue3+Element Plus  │
│ 用户端              │  │ 后台 + 运营         │
└─────────┬──────────┘  └─────────┬──────────┘
          │ Axios (REST/JSON)     │
          └───────────┬───────────┘
                      ▼
          ┌──────────────────────┐
          │  mall-backend        │
          │  Spring Boot 2.7.x   │
          │  Sa-Token 鉴权        │
          │  全局异常 + Result    │
          │  Knife4j API 文档     │
          │                      │
          │  业务包：             │
          │  user / product /    │
          │  cart / address /    │
          │  order / coupon /    │
          │  file / stats /      │
          │  system / common     │
          └──┬────────┬────────┬─┘
             ▼        ▼        ▼
         ┌──────┐ ┌──────┐ ┌──────┐
         │MySQL8│ │Redis │ │MinIO │
         └──────┘ └──────┘ └──────┘
```

数据流：前端 → Axios → Controller → Service（业务规则）→ Mapper（MyBatis-Plus）→ MySQL；缓存层（Redis）由 Service 决定何时读写；图片直传 MinIO，DB 存 URL。

## 3. 后端目录结构

```
mall-backend/
├── pom.xml
├── src/main/java/com/lzs/mall/
│   ├── MallApplication.java
│   ├── common/                 # 通用基础设施
│   │   ├── result/             # Result<T> + ResultCode
│   │   ├── exception/          # BizException + GlobalExceptionHandler
│   │   ├── config/             # Mybatis/Knife4j/SaToken/Redis/Minio/WebMvc 配置
│   │   ├── interceptor/        # Sa-Token 拦截器
│   │   ├── aspect/             # 操作日志 AOP
│   │   ├── util/               # JsonUtil/IdUtil（基于 Hutool 封装）
│   │   ├── mybatis/            # MetaObjectHandler 自动填充
│   │   └── constant/           # 枚举/常量
│   ├── user/                   # 用户 + 角色 + 菜单 RBAC
│   │   ├── controller/  service/  service/impl/  mapper/  entity/  dto/  vo/
│   ├── product/                # 分类/品牌/SPU/SKU/搜索/评价
│   ├── cart/                   # 购物车（DB + Redis）
│   ├── address/                # 收货地址
│   ├── order/                  # 订单/支付/库存扣减/超时关单
│   ├── coupon/                 # 优惠券
│   ├── file/                   # MinIO 上传
│   ├── stats/                  # 后台数据看板
│   └── system/                 # 系统配置/字典
├── src/main/resources/
│   ├── application.yml
│   ├── application-dev.yml
│   ├── mapper/                 # MyBatis XML
│   └── db/init.sql             # 建表 + 种子数据
└── src/test/java/...           # 关键 Service 单测
```

每业务包内部统一：`controller / service / service/impl / mapper / entity / dto / vo`。

## 4. 阿里巴巴开发规约对齐

### 4.1 通用五常字段（所有业务表必加）
```sql
gmt_create    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP                          COMMENT '创建时间',
gmt_modified  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
creator       BIGINT                                                                  COMMENT '创建人ID',
modifier      BIGINT                                                                  COMMENT '修改人ID',
is_deleted    TINYINT(1)  NOT NULL DEFAULT 0                                          COMMENT '逻辑删除 0未删 1已删'
```
- 主键统一 `id BIGINT UNSIGNED AUTO_INCREMENT`。
- MyBatis-Plus `MetaObjectHandler` 自动填充 `gmt_create/gmt_modified/creator/modifier`，从 Sa-Token 取当前用户 ID。
- `@TableLogic` 标 `is_deleted`，逻辑删除全局生效。

### 4.2 表与字段
- 库名/表名/字段：小写蛇形 `snake_case`，禁数字开头。
- 表前缀按业务域：`ums_`（用户）/`pms_`（商品）/`oms_`（订单营销）/`sys_`（系统）。
- 布尔：`is_xxx`，类型 `TINYINT(1)`。
- 字段必含 `COMMENT`。
- 金额：`DECIMAL(10,2)`，禁 `FLOAT/DOUBLE`。
- 字符集 `utf8mb4`、排序规则 `utf8mb4_0900_ai_ci`。

### 4.3 索引
- 主键 `id`，唯一键 `uk_字段名`，普通索引 `idx_字段名`。
- 不建物理外键，应用层维护，但建索引。
- 区分度高字段建索引（`user_id / order_sn / sku_code`）。

### 4.4 DTO/VO/Entity 命名
- Entity：纯库表映射（`User`/`Order` 等，放 `entity` 包）。
- DTO 入参：`*CreateDTO / *UpdateDTO / *QueryDTO`。
- VO 出参：`*VO`（含 `PageVO<T>`）。
- Controller 一律 DTO 进、VO 出，禁用 Entity 直接对外。

### 4.5 接口规范
- URL 全小写连字符；版本前缀 `/api/v1`。
- 资源路径：`/api/v1/orders`、`/api/v1/orders/{id}/cancel`。
- HTTP 方法：GET 查、POST 增、PUT 全量改、PATCH 部分改、DELETE 删。
- 统一 Result：
  ```json
  { "code": 0, "message": "ok", "data": {...}, "traceId": "uuid", "timestamp": 1716200000000 }
  ```
- 分页统一：入参 `pageNum / pageSize`，返回
  ```json
  { "records": [...], "total": 100, "pageNum": 1, "pageSize": 10, "pages": 10 }
  ```

### 4.6 代码规约
- POJO 用 `Long` 不用 `long`；金额用 `BigDecimal`；时间用 `LocalDateTime`。
- 禁 `Date` / `SimpleDateFormat`；用 `DateTimeFormatter`。
- 集合工具：`CollUtil`（Hutool）/`CollectionUtils`。
- 异常：`BizException`（业务码） + 系统异常（500）。
- 日志：`log.info("[模块][操作] msg, key={}, val={}", k, v);`，禁字符串拼接。
- 状态/类型用枚举（`OrderStatusEnum / PayTypeEnum / CouponTypeEnum`），禁魔法值。

### 4.7 安全
- 密码 `BCrypt` 存储。
- 入参 `@Validated` + 分组 `Insert.class / Update.class`。
- 越权：用户维度查询必带 `user_id` 过滤。
- SQL：MyBatis-Plus 参数绑定，禁 `${}` 拼接。

## 5. 数据库设计

### 5.1 用户域 ums_*
```sql
CREATE TABLE ums_user (
  id            BIGINT UNSIGNED AUTO_INCREMENT,
  username      VARCHAR(32)  NOT NULL UNIQUE     COMMENT '用户名',
  password      VARCHAR(100) NOT NULL             COMMENT '密码(BCrypt)',
  nickname      VARCHAR(32)                       COMMENT '昵称',
  phone         VARCHAR(20)                       COMMENT '手机号',
  email         VARCHAR(64)                       COMMENT '邮箱',
  avatar        VARCHAR(255)                      COMMENT '头像URL',
  status        TINYINT(1) NOT NULL DEFAULT 1     COMMENT '状态 1启用 0禁用',
  gmt_create    DATETIME   NOT NULL DEFAULT CURRENT_TIMESTAMP,
  gmt_modified  DATETIME   NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  creator       BIGINT,
  modifier      BIGINT,
  is_deleted    TINYINT(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';
```

其余表（结构均含五常字段，省略列出）：
- `ums_role(id, name, code, description)` — 角色，code 取值：`USER / ADMIN / OPERATOR`
- `ums_user_role(user_id, role_id)` — 用户角色关联
- `ums_menu(id, parent_id, name, path, component, perm_code, type, sort)` — 菜单/权限
- `ums_role_menu(role_id, menu_id)` — 角色菜单关联
- `ums_address(id, user_id, receiver, phone, province, city, district, detail, is_default)` — 收货地址，`uk(user_id, is_default)` 不建（允许多默认时再调整）

### 5.2 商品域 pms_*
- `pms_category(id, parent_id, name, level, sort, icon)` — 三级分类
- `pms_brand(id, name, logo)` — 品牌
- `pms_spu(id, category_id, brand_id, name, sub_title, description, main_image, album, price_low, price_high, status, sale_count)` — SPU
- `pms_spec(id, spu_id, name, options_json)` — 规格组（如 颜色:[红,蓝]，尺寸:[S,M,L]）
- `pms_sku(id, spu_id, sku_code UNIQUE, spec_json, price, stock, lock_stock, image, version)` — SKU
- `pms_comment(id, spu_id, sku_id, user_id, order_id, content, rating, images)` — 评价，唯一键 `uk(order_id, sku_id)`

### 5.3 订单营销域 oms_*
- `oms_cart(id, user_id, sku_id, quantity, checked)` — 购物车，`uk(user_id, sku_id)`，Redis 同步缓存 `cart:{userId}` Hash
- `oms_coupon(id, name, type, threshold, amount, total, received, use_start, use_end, status)` — 优惠券模板
- `oms_user_coupon(id, user_id, coupon_id, status, get_time, use_time, order_id)` — 用户领取记录
- `oms_order(id, order_sn UNIQUE, user_id, total_amount, pay_amount, freight, coupon_id, discount, status, pay_type, pay_time, ship_time, receive_time, address_snapshot_json, remark, version)` — 订单
- `oms_order_item(id, order_id, sku_id, sku_snapshot_json, price, quantity, real_amount)` — 订单商品行

### 5.4 系统域 sys_*
- `sys_config(k, v, desc)` — 系统配置
- `sys_dict(type, label, value, sort)` — 字典
- `sys_log(id, user_id, module, operation, ip, params, result, cost)` — 操作日志

### 5.5 关键约束
- SKU 库存：`stock`（实库存）、`lock_stock`（已下未付锁定）。可用库存 = `stock - lock_stock`。
- 订单/SKU 快照（`address_snapshot_json` / `sku_snapshot_json`）固化下单时数据。
- 订单 `version` 字段做乐观锁。

## 6. 业务流程

### 6.1 注册/登录
- `POST /api/v1/users/register` — 校验唯一性 → BCrypt → 入库 → `StpUtil.login(userId)` → 返回 token。
- `POST /api/v1/users/login` — 验密码 → 登录 → 返回 token + UserVO。
- 鉴权：拦截器 `SaInterceptor`，注解 `@SaCheckLogin / @SaCheckPermission("xxx")`。
- 角色：`USER / ADMIN / OPERATOR`，菜单按 `perm_code` 控制按钮显隐。

### 6.2 商品发布（管理员/运营）
- 创建 SPU → 关联分类/品牌 → 上传图片（MinIO）→ 配规格 → 笛卡尔积生成 SKU → 编辑各 SKU 价格/库存/图 → 保存。
- 上下架：`PATCH /api/v1/products/{id}/status`。

### 6.3 加购物车
- `POST /api/v1/cart/items` body `{skuId, quantity}`。
- Service：`oms_cart` upsert + 同步 Redis Hash `cart:{userId}`。
- 查询：先 Redis，Miss 则回源 DB 并回填。

### 6.4 下单（核心事务）
1. 校验购物车选中项 + 收货地址。
2. 查 SKU 当前价/库存（防商品下架/价格变动）。
3. 应用优惠券（校验门槛/有效期/未使用）。
4. 计算金额：总额 - 优惠 + 运费 = 应付。
5. 事务开始：
   - 乐观锁扣库存：
     ```sql
     UPDATE pms_sku
     SET lock_stock = lock_stock + #{qty}, version = version + 1
     WHERE id = #{skuId}
       AND stock - lock_stock >= #{qty}
       AND version = #{oldVersion}
     ```
     影响行 = 0 → 抛 `BizException(STOCK_NOT_ENOUGH)`。
   - 生成订单号（雪花 ID + 时间前缀）→ 插 `oms_order(status=待付)`。
   - 插 `oms_order_item`（含 `sku_snapshot_json`）。
   - 标记 `oms_user_coupon.status=已使用`。
   - 清购物车选中项（DB + Redis）。
6. 提交事务，返回订单号。

### 6.5 模拟支付
- `POST /api/v1/orders/{orderSn}/pay` body `{payType}`。
- 乐观锁改状态 待付→待发，`pay_time=now`，`lock_stock` 转 `sale_count` 累加，`stock` 实减。

### 6.6 超时关单（@Scheduled）
- 每分钟扫 `oms_order.status=待付 AND create_time < now-30min`。
- 批量改 `status=已取消`，回滚 `lock_stock`，回退优惠券 `status=未使用`。

### 6.7 取消/退款
- 待付：用户取消 → 回滚库存 + 回退券。
- 已支付未发货：用户申请退款 → 运营审批 → `status=退款`，`stock` 加回，`sale_count` 减。

### 6.8 评价
- 仅"已收货"订单可评，唯一索引 `uk(order_id, sku_id)`。

### 6.9 订单状态机
```
待付款 ──支付──▶ 待发货 ──发货──▶ 待收货 ──收货──▶ 已完成
   │                  │                              │
   └─取消/超时─▶已取消  └─申请退款─▶ 退款审批中 ─▶ 已退款
```

## 7. 错误处理 + 统一返回

### 7.1 Result<T>
```java
public class Result<T> {
    private Integer code;
    private String  message;
    private T       data;
    private String  traceId;
    private Long    timestamp;
}
```

### 7.2 ResultCode（5 位业务码，按模块分段）
| code | 含义 |
|------|------|
| 0 | SUCCESS |
| 40001 | PARAM_INVALID |
| 40100 | UNAUTHORIZED |
| 40300 | FORBIDDEN |
| 40400 | NOT_FOUND |
| 40900 | CONFLICT |
| 50000 | SYSTEM_ERROR |
| 60101 | USER_NOT_EXIST |
| 60102 | USER_PASSWORD_WRONG |
| 60201 | PRODUCT_OFF_SHELF |
| 60202 | STOCK_NOT_ENOUGH |
| 60301 | ORDER_STATUS_INVALID |
| 60302 | ORDER_TIMEOUT |
| 60401 | COUPON_USED |
| 60402 | COUPON_EXPIRED |

### 7.3 异常体系
- `BizException(ResultCode, args...)` — 业务已知错。
- `SystemException` — 基础设施错。
- 校验异常 `MethodArgumentNotValidException` → 自动转 `PARAM_INVALID`。

### 7.4 GlobalExceptionHandler
| 异常 | 返回 | 日志 |
|------|------|------|
| BizException | `Result.fail(code, msg)` | WARN |
| Validation | `Result.fail(40001, fieldErrors)` | WARN |
| NotLoginException | `Result.fail(40100)` | INFO |
| NotPermissionException | `Result.fail(40300)` | WARN |
| Exception | `Result.fail(50000)` | ERROR + 堆栈 |

### 7.5 日志
- 每请求 Filter 写 MDC `traceId`，日志 pattern 含 `[%X{traceId}]`。
- AOP `@LogOperation` 记录 `module/operation/params/result/cost`，写 `sys_log`。

### 7.6 前端 Axios 拦截器
- `code=0` → 返 `data`。
- `code=40100` → 跳 `/login`。
- `code=40300` → `ElMessage.error("无权限")`。
- 其他 → `ElMessage.error(msg)`。

## 8. 测试策略

### 8.1 框架
- JUnit 5 + Mockito + AssertJ。

### 8.2 范围
- `OrderService.createOrder` — 库存扣减、价格、优惠券、快照。
- `OrderService.cancelOrder` — 状态机、库存回滚、券回退。
- `OrderService.payOrder` — 状态流转、`lock_stock→stock`/`sale_count`。
- `OrderTimeoutTask.scan` — 超时筛选 + 批量关单 + 回滚。
- `CouponService.use / refund` — 状态校验。
- `StockService.lock / release` — 乐观锁影响行数判断。
- `UserService.register / login` — 唯一性 + 密码。
- `CartService.add / checkout` — DB+Redis 一致性。

### 8.3 Mock 策略
- Mapper 全 Mock，不连库。
- `StringRedisTemplate` Mock。
- `StpUtil` 静态 Mock（`Mockito.mockStatic`）。

### 8.4 不写
- Controller（Knife4j 手测）。
- Mapper SQL（不引 testcontainers）。
- 前端单测。

### 8.5 覆盖率
- 核心 Service 行覆盖 ≥ 70%。

## 9. 前端工程

### 9.1 通用栈
Vue 3 + Vite + TS + Element Plus + Pinia + Vue Router 4 + Axios + VueUse + Sass。

### 9.2 目录结构（两端通用）
```
src/
├── api/             # 按业务包对齐：user.ts/product.ts/order.ts/...
├── assets/
├── components/
├── views/
├── router/
├── stores/
├── utils/           # request.ts(axios)/auth.ts/format.ts
├── types/
├── styles/
├── App.vue
└── main.ts
```

### 9.3 mall-portal-web 页面
- 首页（轮播/分类/推荐 SPU）
- 分类页 / 搜索结果页
- 商品详情（规格选择、加购、立购、评价）
- 购物车
- 结算页（地址/优惠券/支付方式/提交）
- 我的订单（列表/详情/取消/付款/确认收货/评价）
- 个人中心（资料/地址/我的优惠券）
- 登录/注册

### 9.4 mall-admin-web 页面
- 登录
- 仪表盘（销售额折线/订单数/今日新增用户）
- 商品管理（分类/品牌/SPU 列表/SPU 编辑/SKU 列表）
- 订单管理（列表/详情/发货/退款审批）
- 营销（优惠券创建/列表/发放）
- 用户管理（列表/状态切换）
- 评价管理
- 系统（角色/菜单/字典/操作日志）

### 9.5 鉴权
- 路由守卫：未登录跳 `/login`；登录后调 `/api/v1/users/menus` 动态生成路由。
- 按钮级权限：自定义指令 `v-perm="'product:edit'"`。

### 9.6 接口对接
- baseURL：`/api/v1`。
- 后端 CORS 允许 dev 源：`http://localhost:5173`、`http://localhost:5174`。
- Token：存 `localStorage.satoken`，请求头 `satoken: xxx`（Sa-Token 默认头名）。

## 10. 开发与运行

### 10.1 后端
- JDK 8、Maven 3.6+、MySQL 8、Redis 6+、MinIO（Docker 跑：`minio/minio server /data`）。
- 启动：`mvn spring-boot:run` 或 IDE 启动 `MallApplication`。
- 端口默认 `8080`，上下文 `/api/v1`。
- 初始化：执行 `src/main/resources/db/init.sql`。

### 10.2 前端
- Node 18+、pnpm 或 npm。
- `cd mall-portal-web && npm i && npm run dev`（端口 5173）。
- `cd mall-admin-web  && npm i && npm run dev`（端口 5174）。

### 10.3 仓库结构（仓库根）
```
mall/
├── README.md
├── docs/superpowers/specs/2026-05-21-mall-design.md   # 本文档
├── mall-backend/
├── mall-portal-web/
└── mall-admin-web/
```

## 11. 模块清单（与需求 14 项对应）

| # | 模块 | 实现位置 | 关键点 |
|---|------|----------|--------|
| 1 | 用户注册/登录 | `user/` | Sa-Token + BCrypt |
| 2 | 商品分类（三级） | `product/` | `pms_category.parent_id+level` |
| 3 | 商品 + SKU | `product/` | 规格笛卡尔积 |
| 4 | 购物车 | `cart/` | DB + Redis 同步 |
| 5 | 收货地址 | `address/` | 默认地址唯一 |
| 6 | 订单全流程 | `order/` | 状态机 + 快照 |
| 7 | 模拟支付 | `order/` | 状态流转 |
| 8 | 库存扣减 | `product/`+`order/` | 乐观锁 |
| 9 | 优惠券 | `coupon/` | 模板 + 用户领取 |
| 10 | 商品搜索 | `product/` | DB LIKE，不上 ES |
| 11 | 商品评价 | `product/` | `uk(order_id, sku_id)` |
| 12 | 后台数据看板 | `stats/` | 简单聚合 SQL |
| 13 | 文件上传 | `file/` | MinIO 直传 |
| 14 | 权限管理 | `user/` | RBAC 角色-菜单-按钮 |

## 12. 非目标 / YAGNI

- 不做：Elasticsearch、消息队列、微服务拆分、Docker 编排、真实支付沙箱、多商户、分布式锁、CDN。
- 留作进阶：Redis 预扣库存 + Lua、RabbitMQ 死信延时关单、ES 搜索、Docker Compose 一键部署。
