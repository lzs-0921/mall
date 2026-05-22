-- ============================================
-- Mall 项目数据库初始化脚本
-- DB: mall  charset utf8mb4  collation utf8mb4_0900_ai_ci
-- ============================================

CREATE DATABASE IF NOT EXISTS mall
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE mall;

-- ---------- 用户域 ums_* ----------

DROP TABLE IF EXISTS ums_user;
CREATE TABLE ums_user (
  id            BIGINT UNSIGNED AUTO_INCREMENT,
  username      VARCHAR(32)  NOT NULL UNIQUE                                  COMMENT '用户名',
  password      VARCHAR(100) NOT NULL                                          COMMENT '密码(BCrypt)',
  nickname      VARCHAR(32)                                                   COMMENT '昵称',
  phone         VARCHAR(20)                                                   COMMENT '手机号',
  email         VARCHAR(64)                                                   COMMENT '邮箱',
  avatar        VARCHAR(255)                                                  COMMENT '头像URL',
  status        TINYINT(1)   NOT NULL DEFAULT 1                               COMMENT '状态 1启用 0禁用',
  gmt_create    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  gmt_modified  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  creator       BIGINT,
  modifier      BIGINT,
  is_deleted    TINYINT(1)   NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

DROP TABLE IF EXISTS ums_role;
CREATE TABLE ums_role (
  id            BIGINT UNSIGNED AUTO_INCREMENT,
  name          VARCHAR(32) NOT NULL                                          COMMENT '角色名',
  code          VARCHAR(32) NOT NULL UNIQUE                                   COMMENT '角色码 USER/ADMIN/OPERATOR',
  description   VARCHAR(255)                                                  COMMENT '说明',
  gmt_create    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  gmt_modified  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  creator       BIGINT,
  modifier      BIGINT,
  is_deleted    TINYINT(1)  NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

DROP TABLE IF EXISTS ums_user_role;
CREATE TABLE ums_user_role (
  id            BIGINT UNSIGNED AUTO_INCREMENT,
  user_id       BIGINT NOT NULL,
  role_id       BIGINT NOT NULL,
  gmt_create    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  gmt_modified  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  creator       BIGINT,
  modifier      BIGINT,
  is_deleted    TINYINT(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_role (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联';

DROP TABLE IF EXISTS ums_menu;
CREATE TABLE ums_menu (
  id            BIGINT UNSIGNED AUTO_INCREMENT,
  parent_id     BIGINT       NOT NULL DEFAULT 0                               COMMENT '父菜单',
  name          VARCHAR(64)  NOT NULL                                         COMMENT '名称',
  path          VARCHAR(128)                                                  COMMENT '前端路径',
  component     VARCHAR(128)                                                  COMMENT '组件',
  perm_code     VARCHAR(64)                                                   COMMENT '权限码',
  type          TINYINT(1)   NOT NULL                                         COMMENT '1目录 2菜单 3按钮',
  sort          INT          NOT NULL DEFAULT 0,
  gmt_create    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  gmt_modified  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  creator       BIGINT,
  modifier      BIGINT,
  is_deleted    TINYINT(1)   NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_parent (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单/权限';

DROP TABLE IF EXISTS ums_role_menu;
CREATE TABLE ums_role_menu (
  id            BIGINT UNSIGNED AUTO_INCREMENT,
  role_id       BIGINT NOT NULL,
  menu_id       BIGINT NOT NULL,
  gmt_create    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  gmt_modified  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  creator       BIGINT,
  modifier      BIGINT,
  is_deleted    TINYINT(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_role_menu (role_id, menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联';

DROP TABLE IF EXISTS ums_address;
CREATE TABLE ums_address (
  id            BIGINT UNSIGNED AUTO_INCREMENT,
  user_id       BIGINT       NOT NULL,
  receiver      VARCHAR(32)  NOT NULL                                         COMMENT '收货人',
  phone         VARCHAR(20)  NOT NULL                                         COMMENT '电话',
  province      VARCHAR(32)  NOT NULL,
  city          VARCHAR(32)  NOT NULL,
  district      VARCHAR(32)  NOT NULL,
  detail        VARCHAR(255) NOT NULL                                         COMMENT '详细地址',
  is_default    TINYINT(1)   NOT NULL DEFAULT 0                               COMMENT '是否默认',
  gmt_create    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  gmt_modified  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  creator       BIGINT,
  modifier      BIGINT,
  is_deleted    TINYINT(1)   NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收货地址';

-- ---------- 商品域 pms_* ----------

DROP TABLE IF EXISTS pms_category;
CREATE TABLE pms_category (
  id            BIGINT UNSIGNED AUTO_INCREMENT,
  parent_id     BIGINT      NOT NULL DEFAULT 0,
  name          VARCHAR(64) NOT NULL,
  level         TINYINT(1)  NOT NULL                                          COMMENT '1/2/3',
  sort          INT         NOT NULL DEFAULT 0,
  icon          VARCHAR(255),
  gmt_create    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  gmt_modified  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  creator       BIGINT,
  modifier      BIGINT,
  is_deleted    TINYINT(1)  NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_parent (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类';

DROP TABLE IF EXISTS pms_brand;
CREATE TABLE pms_brand (
  id            BIGINT UNSIGNED AUTO_INCREMENT,
  name          VARCHAR(64)  NOT NULL,
  logo          VARCHAR(255),
  gmt_create    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  gmt_modified  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  creator       BIGINT,
  modifier      BIGINT,
  is_deleted    TINYINT(1)   NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='品牌';

DROP TABLE IF EXISTS pms_spu;
CREATE TABLE pms_spu (
  id            BIGINT UNSIGNED AUTO_INCREMENT,
  category_id   BIGINT       NOT NULL,
  brand_id      BIGINT,
  name          VARCHAR(128) NOT NULL,
  sub_title     VARCHAR(255),
  description   TEXT,
  main_image    VARCHAR(255),
  album         TEXT                                                          COMMENT 'JSON 数组 URL',
  price_low     DECIMAL(10,2) NOT NULL DEFAULT 0,
  price_high    DECIMAL(10,2) NOT NULL DEFAULT 0,
  status        TINYINT(1)   NOT NULL DEFAULT 0                               COMMENT '0下架 1上架',
  sale_count    INT          NOT NULL DEFAULT 0,
  gmt_create    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  gmt_modified  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  creator       BIGINT,
  modifier      BIGINT,
  is_deleted    TINYINT(1)   NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_category (category_id),
  KEY idx_brand (brand_id),
  KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品SPU';

DROP TABLE IF EXISTS pms_spec;
CREATE TABLE pms_spec (
  id            BIGINT UNSIGNED AUTO_INCREMENT,
  spu_id        BIGINT      NOT NULL,
  name          VARCHAR(64) NOT NULL                                          COMMENT '规格名 颜色/尺寸',
  options_json  VARCHAR(1000) NOT NULL                                        COMMENT 'JSON 数组',
  gmt_create    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  gmt_modified  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  creator       BIGINT,
  modifier      BIGINT,
  is_deleted    TINYINT(1)  NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_spu (spu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品规格组';

DROP TABLE IF EXISTS pms_sku;
CREATE TABLE pms_sku (
  id            BIGINT UNSIGNED AUTO_INCREMENT,
  spu_id        BIGINT        NOT NULL,
  sku_code      VARCHAR(64)   NOT NULL UNIQUE,
  spec_json     VARCHAR(1000)                                                 COMMENT '{颜色:红, 尺寸:M}',
  price         DECIMAL(10,2) NOT NULL,
  stock         INT           NOT NULL DEFAULT 0                              COMMENT '实库存',
  lock_stock    INT           NOT NULL DEFAULT 0                              COMMENT '锁定库存',
  image         VARCHAR(255),
  version       INT           NOT NULL DEFAULT 0                              COMMENT '乐观锁',
  gmt_create    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  gmt_modified  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  creator       BIGINT,
  modifier      BIGINT,
  is_deleted    TINYINT(1)    NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_spu (spu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品SKU';

DROP TABLE IF EXISTS pms_comment;
CREATE TABLE pms_comment (
  id            BIGINT UNSIGNED AUTO_INCREMENT,
  spu_id        BIGINT NOT NULL,
  sku_id        BIGINT NOT NULL,
  user_id       BIGINT NOT NULL,
  order_id      BIGINT NOT NULL,
  content       VARCHAR(1000),
  rating        TINYINT(1) NOT NULL DEFAULT 5                                 COMMENT '1-5',
  images        TEXT,
  gmt_create    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  gmt_modified  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  creator       BIGINT,
  modifier      BIGINT,
  is_deleted    TINYINT(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_order_sku (order_id, sku_id),
  KEY idx_spu (spu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品评价';

-- ---------- 订单营销域 oms_* ----------

DROP TABLE IF EXISTS oms_cart;
CREATE TABLE oms_cart (
  id            BIGINT UNSIGNED AUTO_INCREMENT,
  user_id       BIGINT     NOT NULL,
  sku_id        BIGINT     NOT NULL,
  quantity      INT        NOT NULL,
  checked       TINYINT(1) NOT NULL DEFAULT 1,
  gmt_create    DATETIME   NOT NULL DEFAULT CURRENT_TIMESTAMP,
  gmt_modified  DATETIME   NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  creator       BIGINT,
  modifier      BIGINT,
  is_deleted    TINYINT(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_sku (user_id, sku_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车';

DROP TABLE IF EXISTS oms_coupon;
CREATE TABLE oms_coupon (
  id            BIGINT UNSIGNED AUTO_INCREMENT,
  name          VARCHAR(64)   NOT NULL,
  type          TINYINT(1)    NOT NULL                                        COMMENT '1满减 2折扣',
  threshold     DECIMAL(10,2) NOT NULL DEFAULT 0                              COMMENT '门槛',
  amount        DECIMAL(10,2) NOT NULL                                         COMMENT '面额/折扣',
  total         INT           NOT NULL                                         COMMENT '总量',
  received      INT           NOT NULL DEFAULT 0,
  use_start     DATETIME      NOT NULL,
  use_end       DATETIME      NOT NULL,
  status        TINYINT(1)    NOT NULL DEFAULT 1                              COMMENT '0停用 1启用',
  gmt_create    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  gmt_modified  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  creator       BIGINT,
  modifier      BIGINT,
  is_deleted    TINYINT(1)    NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券模板';

DROP TABLE IF EXISTS oms_user_coupon;
CREATE TABLE oms_user_coupon (
  id            BIGINT UNSIGNED AUTO_INCREMENT,
  user_id       BIGINT NOT NULL,
  coupon_id     BIGINT NOT NULL,
  status        TINYINT(1) NOT NULL DEFAULT 0                                 COMMENT '0未使用 1已使用 2已过期',
  get_time      DATETIME,
  use_time      DATETIME,
  order_id      BIGINT,
  gmt_create    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  gmt_modified  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  creator       BIGINT,
  modifier      BIGINT,
  is_deleted    TINYINT(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_user (user_id),
  KEY idx_coupon (coupon_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券';

DROP TABLE IF EXISTS oms_order;
CREATE TABLE oms_order (
  id                     BIGINT UNSIGNED AUTO_INCREMENT,
  order_sn               VARCHAR(32)   NOT NULL UNIQUE,
  user_id                BIGINT        NOT NULL,
  total_amount           DECIMAL(10,2) NOT NULL                              COMMENT '商品总额',
  pay_amount             DECIMAL(10,2) NOT NULL                              COMMENT '实付',
  freight                DECIMAL(10,2) NOT NULL DEFAULT 0,
  coupon_id              BIGINT,
  discount               DECIMAL(10,2) NOT NULL DEFAULT 0,
  status                 TINYINT(1)    NOT NULL                              COMMENT '0待付 1待发 2待收 3完成 4已取消 5退款中 6已退款',
  pay_type               TINYINT(1)                                          COMMENT '1模拟支付',
  pay_time               DATETIME,
  ship_time              DATETIME,
  receive_time           DATETIME,
  address_snapshot_json  VARCHAR(1000) NOT NULL,
  remark                 VARCHAR(255),
  version                INT           NOT NULL DEFAULT 0,
  gmt_create             DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  gmt_modified           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  creator                BIGINT,
  modifier               BIGINT,
  is_deleted             TINYINT(1)    NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_user (user_id),
  KEY idx_status (status),
  KEY idx_create (gmt_create)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单';

DROP TABLE IF EXISTS oms_order_item;
CREATE TABLE oms_order_item (
  id                BIGINT UNSIGNED AUTO_INCREMENT,
  order_id          BIGINT        NOT NULL,
  sku_id            BIGINT        NOT NULL,
  sku_snapshot_json VARCHAR(2000) NOT NULL,
  price             DECIMAL(10,2) NOT NULL,
  quantity          INT           NOT NULL,
  real_amount       DECIMAL(10,2) NOT NULL,
  gmt_create        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  gmt_modified      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  creator           BIGINT,
  modifier          BIGINT,
  is_deleted        TINYINT(1)    NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单商品行';

-- ---------- 系统域 sys_* ----------

DROP TABLE IF EXISTS sys_config;
CREATE TABLE sys_config (
  id            BIGINT UNSIGNED AUTO_INCREMENT,
  `k`           VARCHAR(64) NOT NULL UNIQUE,
  `v`           VARCHAR(1000),
  description   VARCHAR(255),
  gmt_create    DATETIME   NOT NULL DEFAULT CURRENT_TIMESTAMP,
  gmt_modified  DATETIME   NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  creator       BIGINT,
  modifier      BIGINT,
  is_deleted    TINYINT(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置';

DROP TABLE IF EXISTS sys_dict;
CREATE TABLE sys_dict (
  id            BIGINT UNSIGNED AUTO_INCREMENT,
  type          VARCHAR(64) NOT NULL,
  label         VARCHAR(64) NOT NULL,
  value         VARCHAR(64) NOT NULL,
  sort          INT NOT NULL DEFAULT 0,
  gmt_create    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  gmt_modified  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  creator       BIGINT,
  modifier      BIGINT,
  is_deleted    TINYINT(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典';

DROP TABLE IF EXISTS sys_log;
CREATE TABLE sys_log (
  id            BIGINT UNSIGNED AUTO_INCREMENT,
  user_id       BIGINT,
  module        VARCHAR(64),
  operation     VARCHAR(255),
  ip            VARCHAR(64),
  params        TEXT,
  result        TEXT,
  cost          INT                                                          COMMENT '耗时ms',
  gmt_create    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  gmt_modified  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  creator       BIGINT,
  modifier      BIGINT,
  is_deleted    TINYINT(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_user (user_id),
  KEY idx_create (gmt_create)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志';

-- ---------- 种子数据 ----------

-- 角色
INSERT INTO ums_role (id, name, code, description) VALUES
  (1, '管理员',   'ADMIN',    '系统管理员'),
  (2, '运营',     'OPERATOR', '运营人员'),
  (3, '普通用户', 'USER',     '普通注册用户');

-- 默认 admin/123456 (BCrypt)
INSERT INTO ums_user (id, username, password, nickname, status)
VALUES (1, 'admin', '$2a$10$8h8tiGwz5dyKtPHRD7kcTO5u34dMDbEBiQMaQZsKDGkKoBpfjQQj2', '超级管理员', 1);

-- admin → ADMIN
INSERT INTO ums_user_role (user_id, role_id) VALUES (1, 1);

-- 菜单 (type: 1=目录 2=菜单 3=按钮)
INSERT INTO ums_menu (id, parent_id, name, path, component, perm_code, type, sort) VALUES
  (100, 0,   '系统管理', '/system',       NULL,                NULL,                1, 100),
  (200, 0,   '用户管理', '/users',        NULL,                NULL,                1, 200);

INSERT INTO ums_menu (id, parent_id, name, path, component, perm_code, type, sort) VALUES
  (110, 100, '角色管理', '/system/roles', 'system/RoleList',   NULL,                2, 110),
  (111, 110, '角色查询', NULL,            NULL,                'role:list',         3, 111),
  (112, 110, '角色编辑', NULL,            NULL,                'role:edit',         3, 112),
  (113, 110, '角色删除', NULL,            NULL,                'role:delete',       3, 113),
  (114, 110, '分配菜单', NULL,            NULL,                'role:assignMenu',   3, 114),
  (120, 100, '菜单管理', '/system/menus', 'system/MenuList',   NULL,                2, 120),
  (121, 120, '菜单查询', NULL,            NULL,                'menu:list',         3, 121),
  (122, 120, '菜单编辑', NULL,            NULL,                'menu:edit',         3, 122),
  (123, 120, '菜单删除', NULL,            NULL,                'menu:delete',       3, 123);

INSERT INTO ums_menu (id, parent_id, name, path, component, perm_code, type, sort) VALUES
  (210, 200, '用户列表', '/users/list',   'users/UserList',    NULL,                2, 210),
  (211, 210, '用户查询', NULL,            NULL,                'user:list',         3, 211),
  (212, 210, '启用禁用', NULL,            NULL,                'user:edit',         3, 212),
  (213, 210, '分配角色', NULL,            NULL,                'user:assignRole',   3, 213);

-- ADMIN 拥有全部菜单
INSERT INTO ums_role_menu (role_id, menu_id)
SELECT 1, id FROM ums_menu;
