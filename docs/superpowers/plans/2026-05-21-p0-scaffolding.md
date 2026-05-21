# P0 基础设施脚手架 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 搭建 mall 项目后端 Spring Boot 脚手架（含 MyBatis-Plus、Sa-Token、Knife4j、Redis、MinIO、Result、全局异常、五常字段自动填充、DB 初始化）与两个前端 Vue3 工程脚手架（portal + admin），使后端可启动、Knife4j 可访问、前端可登录页打开并对接后端健康检查接口。

**Architecture:** 后端单模块 Maven，业务包按 `common/user/product/...` 拆分；本任务只建 `common` 子包 + `MallApplication` + 全部 DB 表（init.sql）；前端两个独立 Vite 工程，复用相同目录结构。

**Tech Stack:** JDK 8 / Maven 3.6+ / Spring Boot 2.7.18 / MyBatis-Plus 3.5.5 / Sa-Token 1.37.0 / Knife4j 4.4.0 / Redis 6+ / MinIO 8.5.7 / Hutool 5.8.25 / Lombok / Hibernate Validator；前端 Vue 3.4 / Vite 5 / TS 5 / Element Plus 2.6 / Pinia 2.1 / Vue Router 4 / Axios 1.6 / Sass。

---

## 文件结构

### 后端 mall-backend/
```
pom.xml                                                     # 创建
src/main/java/com/lzs/mall/
  MallApplication.java                                      # 启动类
  common/
    result/
      Result.java                                           # 统一返回
      ResultCode.java                                       # 业务码枚举
      PageVO.java                                           # 分页 VO
    exception/
      BizException.java                                     # 业务异常
      GlobalExceptionHandler.java                           # 全局异常处理
    config/
      MybatisPlusConfig.java                                # 分页插件 + 乐观锁
      Knife4jConfig.java                                    # API 文档
      SaTokenConfig.java                                    # 鉴权拦截器
      RedisConfig.java                                      # Redis 序列化
      MinioConfig.java                                      # MinIO 客户端
      WebMvcConfig.java                                     # CORS
    interceptor/                                            # 占位空目录
    aspect/                                                 # 占位空目录
    util/
      JsonUtil.java                                         # 基于 Hutool 的 JSON 工具
    mybatis/
      MetaObjectHandlerImpl.java                            # 五常字段自动填充
    constant/
      CommonConstants.java                                  # 常量
    web/
      HealthController.java                                 # /health 健康检查接口（验证脚手架）
src/main/resources/
  application.yml                                           # 主配置
  application-dev.yml                                       # 开发环境
  db/init.sql                                               # 建表 + 种子数据
  logback-spring.xml                                        # 日志配置
src/test/java/com/lzs/mall/
  MallApplicationTests.java                                 # 上下文加载测试
  common/result/ResultTest.java                             # Result 单测
```

### 前端 mall-portal-web/、mall-admin-web/
```
package.json
vite.config.ts
tsconfig.json
tsconfig.node.json
index.html
.env.development                                            # API base url
src/
  main.ts
  App.vue
  router/index.ts
  stores/index.ts
  utils/request.ts                                          # axios 封装
  utils/auth.ts                                             # token 存取
  types/api.ts                                              # Result/PageVO 类型
  api/health.ts                                             # 健康检查
  views/Login.vue                                           # 登录页占位
  views/Home.vue                                            # 首页占位（展示 /health 返回）
  styles/index.scss
```

### 仓库根（mall/）
```
.gitignore                                                  # 忽略 target/、node_modules/、.idea/、*.iml、dist/ 等
README.md                                                   # 已有，无需改动
mall-backend/                                               # 新增
mall-portal-web/                                            # 新增
mall-admin-web/                                             # 新增
docs/superpowers/plans/2026-05-21-p0-scaffolding.md         # 本文档
```

---

## Task 1：仓库根 `.gitignore`

**Files:**
- Create: `mall/.gitignore`

- [ ] **Step 1: 创建 .gitignore**

写入文件 `mall/.gitignore`：

```gitignore
# Java
target/
*.class
*.jar
*.war
*.log
hs_err_pid*

# IDE
.idea/
*.iml
*.iws
*.ipr
.vscode/
.settings/
.project
.classpath
.factorypath

# Maven
.mvn/
mvnw
mvnw.cmd

# Node
node_modules/
dist/
dist-ssr/
.local
.DS_Store
*.local
npm-debug.log*
yarn-debug.log*
yarn-error.log*
pnpm-debug.log*

# Env
.env
.env.*.local
.env.local
!.env.development
!.env.production

# OS
Thumbs.db
```

- [ ] **Step 2: 提交**

```bash
cd D:/soft/github_project/mall
git add .gitignore
git commit -m "chore: add root .gitignore"
```

---

## Task 2：后端 pom.xml

**Files:**
- Create: `mall/mall-backend/pom.xml`

- [ ] **Step 1: 创建 pom.xml**

写入 `mall/mall-backend/pom.xml`：

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>2.7.18</version>
        <relativePath/>
    </parent>

    <groupId>com.lzs</groupId>
    <artifactId>mall-backend</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>mall-backend</name>
    <description>Mall backend service</description>

    <properties>
        <java.version>1.8</java.version>
        <maven.compiler.source>1.8</maven.compiler.source>
        <maven.compiler.target>1.8</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <mybatis-plus.version>3.5.5</mybatis-plus.version>
        <sa-token.version>1.37.0</sa-token.version>
        <knife4j.version>4.4.0</knife4j.version>
        <hutool.version>5.8.25</hutool.version>
        <minio.version>8.5.7</minio.version>
        <jjwt.version>0.11.5</jjwt.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-aop</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-redis</artifactId>
        </dependency>

        <dependency>
            <groupId>com.baomidou</groupId>
            <artifactId>mybatis-plus-boot-starter</artifactId>
            <version>${mybatis-plus.version}</version>
        </dependency>
        <dependency>
            <groupId>mysql</groupId>
            <artifactId>mysql-connector-java</artifactId>
            <scope>runtime</scope>
        </dependency>

        <dependency>
            <groupId>cn.dev33</groupId>
            <artifactId>sa-token-spring-boot-starter</artifactId>
            <version>${sa-token.version}</version>
        </dependency>
        <dependency>
            <groupId>cn.dev33</groupId>
            <artifactId>sa-token-redis-jackson</artifactId>
            <version>${sa-token.version}</version>
        </dependency>

        <dependency>
            <groupId>com.github.xiaoymin</groupId>
            <artifactId>knife4j-openapi3-jakarta-spring-boot-starter</artifactId>
            <version>${knife4j.version}</version>
        </dependency>

        <dependency>
            <groupId>cn.hutool</groupId>
            <artifactId>hutool-all</artifactId>
            <version>${hutool.version}</version>
        </dependency>

        <dependency>
            <groupId>io.minio</groupId>
            <artifactId>minio</artifactId>
            <version>${minio.version}</version>
        </dependency>

        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.assertj</groupId>
            <artifactId>assertj-core</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

注意：Knife4j 4.4.0 用 OpenAPI3，Spring Boot 2.7 兼容（`knife4j-openapi3-jakarta` 在 SB2.7 上仍可用，因 2.7 仍 javax，但该 starter 自身仅依赖 swagger-ui，不与 javax 冲突）。若启动失败请回退到 `knife4j-openapi3-spring-boot-starter:4.4.0`。

- [ ] **Step 2: 验证 Maven 解析**

Run: `cd D:/soft/github_project/mall/mall-backend && mvn -N -q help:effective-pom > /tmp/effective.xml 2>&1; head -5 /tmp/effective.xml`

Expected: 输出 XML 头，无 ERROR。

- [ ] **Step 3: 下载依赖**

Run: `cd D:/soft/github_project/mall/mall-backend && mvn -q dependency:resolve`

Expected: 退出码 0。

- [ ] **Step 4: 提交**

```bash
cd D:/soft/github_project/mall
git add mall-backend/pom.xml
git commit -m "build: add mall-backend Maven pom with Spring Boot 2.7 stack"
```

---

## Task 3：启动类 + 健康检查 controller

**Files:**
- Create: `mall/mall-backend/src/main/java/com/lzs/mall/MallApplication.java`
- Create: `mall/mall-backend/src/main/java/com/lzs/mall/common/web/HealthController.java`

- [ ] **Step 1: 创建启动类**

`mall/mall-backend/src/main/java/com/lzs/mall/MallApplication.java`：

```java
package com.lzs.mall;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.lzs.mall.**.mapper")
@EnableScheduling
public class MallApplication {
    public static void main(String[] args) {
        SpringApplication.run(MallApplication.class, args);
    }
}
```

- [ ] **Step 2: 创建 HealthController**

`mall/mall-backend/src/main/java/com/lzs/mall/common/web/HealthController.java`：

```java
package com.lzs.mall.common.web;

import com.lzs.mall.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@Tag(name = "健康检查")
@RestController
@RequestMapping("/health")
public class HealthController {

    @Operation(summary = "健康检查")
    @GetMapping
    public Result<Map<String, Object>> ping() {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "UP");
        data.put("service", "mall-backend");
        data.put("timestamp", System.currentTimeMillis());
        return Result.success(data);
    }
}
```

- [ ] **Step 3: 提交**

```bash
cd D:/soft/github_project/mall
git add mall-backend/src/main/java/com/lzs/mall/MallApplication.java mall-backend/src/main/java/com/lzs/mall/common/web/HealthController.java
git commit -m "feat(common): add application bootstrap and /health endpoint"
```

注：此时编译会失败（Result 尚未创建）。Task 4 完成后再编译。

---

## Task 4：Result / ResultCode / PageVO（先写测试，TDD）

**Files:**
- Create: `mall/mall-backend/src/main/java/com/lzs/mall/common/result/Result.java`
- Create: `mall/mall-backend/src/main/java/com/lzs/mall/common/result/ResultCode.java`
- Create: `mall/mall-backend/src/main/java/com/lzs/mall/common/result/PageVO.java`
- Create: `mall/mall-backend/src/test/java/com/lzs/mall/common/result/ResultTest.java`

- [ ] **Step 1: 写失败测试**

`mall/mall-backend/src/test/java/com/lzs/mall/common/result/ResultTest.java`：

```java
package com.lzs.mall.common.result;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ResultTest {

    @Test
    void success_should_return_code_0_and_data() {
        Result<String> r = Result.success("hello");
        assertThat(r.getCode()).isEqualTo(0);
        assertThat(r.getMessage()).isEqualTo("ok");
        assertThat(r.getData()).isEqualTo("hello");
        assertThat(r.getTimestamp()).isNotNull();
    }

    @Test
    void fail_should_use_result_code() {
        Result<Void> r = Result.fail(ResultCode.PARAM_INVALID);
        assertThat(r.getCode()).isEqualTo(40001);
        assertThat(r.getMessage()).isEqualTo(ResultCode.PARAM_INVALID.getMessage());
        assertThat(r.getData()).isNull();
    }

    @Test
    void fail_with_custom_message_should_override() {
        Result<Void> r = Result.fail(ResultCode.PARAM_INVALID, "username is blank");
        assertThat(r.getCode()).isEqualTo(40001);
        assertThat(r.getMessage()).isEqualTo("username is blank");
    }
}
```

- [ ] **Step 2: 运行测试确认失败**

Run: `cd D:/soft/github_project/mall/mall-backend && mvn -q test -Dtest=ResultTest`

Expected: 编译错误，找不到 `Result`/`ResultCode`。

- [ ] **Step 3: 创建 ResultCode**

`mall/mall-backend/src/main/java/com/lzs/mall/common/result/ResultCode.java`：

```java
package com.lzs.mall.common.result;

import lombok.Getter;

@Getter
public enum ResultCode {
    SUCCESS(0, "ok"),
    PARAM_INVALID(40001, "参数错误"),
    UNAUTHORIZED(40100, "未登录"),
    FORBIDDEN(40300, "无权限"),
    NOT_FOUND(40400, "资源不存在"),
    CONFLICT(40900, "资源冲突"),
    SYSTEM_ERROR(50000, "系统繁忙"),

    USER_NOT_EXIST(60101, "用户不存在"),
    USER_PASSWORD_WRONG(60102, "用户名或密码错误"),
    USER_USERNAME_EXIST(60103, "用户名已存在"),

    PRODUCT_OFF_SHELF(60201, "商品已下架"),
    STOCK_NOT_ENOUGH(60202, "库存不足"),

    ORDER_STATUS_INVALID(60301, "订单状态不允许该操作"),
    ORDER_TIMEOUT(60302, "订单已超时"),
    ORDER_NOT_EXIST(60303, "订单不存在"),

    COUPON_USED(60401, "优惠券已使用"),
    COUPON_EXPIRED(60402, "优惠券已过期"),
    COUPON_NOT_AVAILABLE(60403, "优惠券不可用");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
```

- [ ] **Step 4: 创建 Result**

`mall/mall-backend/src/main/java/com/lzs/mall/common/result/Result.java`：

```java
package com.lzs.mall.common.result;

import lombok.Data;
import org.slf4j.MDC;

import java.io.Serializable;

@Data
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer code;
    private String  message;
    private T       data;
    private String  traceId;
    private Long    timestamp;

    private Result() {
        this.timestamp = System.currentTimeMillis();
        this.traceId = MDC.get("traceId");
    }

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> success(T data) {
        Result<T> r = new Result<>();
        r.code = ResultCode.SUCCESS.getCode();
        r.message = ResultCode.SUCCESS.getMessage();
        r.data = data;
        return r;
    }

    public static <T> Result<T> fail(ResultCode rc) {
        Result<T> r = new Result<>();
        r.code = rc.getCode();
        r.message = rc.getMessage();
        return r;
    }

    public static <T> Result<T> fail(ResultCode rc, String message) {
        Result<T> r = new Result<>();
        r.code = rc.getCode();
        r.message = message;
        return r;
    }

    public static <T> Result<T> fail(Integer code, String message) {
        Result<T> r = new Result<>();
        r.code = code;
        r.message = message;
        return r;
    }
}
```

- [ ] **Step 5: 创建 PageVO**

`mall/mall-backend/src/main/java/com/lzs/mall/common/result/PageVO.java`：

```java
package com.lzs.mall.common.result;

import lombok.Data;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

@Data
public class PageVO<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<T> records;
    private Long    total;
    private Long    pageNum;
    private Long    pageSize;
    private Long    pages;

    public static <T> PageVO<T> of(List<T> records, long total, long pageNum, long pageSize) {
        PageVO<T> v = new PageVO<>();
        v.records = records == null ? Collections.emptyList() : records;
        v.total = total;
        v.pageNum = pageNum;
        v.pageSize = pageSize;
        v.pages = pageSize == 0 ? 0 : (total + pageSize - 1) / pageSize;
        return v;
    }
}
```

- [ ] **Step 6: 运行测试通过**

Run: `cd D:/soft/github_project/mall/mall-backend && mvn -q test -Dtest=ResultTest`

Expected: BUILD SUCCESS。

- [ ] **Step 7: 提交**

```bash
cd D:/soft/github_project/mall
git add mall-backend/src/main/java/com/lzs/mall/common/result mall-backend/src/test/java/com/lzs/mall/common/result
git commit -m "feat(common): add Result/ResultCode/PageVO with tests"
```

---

## Task 5：BizException + 全局异常处理

**Files:**
- Create: `mall/mall-backend/src/main/java/com/lzs/mall/common/exception/BizException.java`
- Create: `mall/mall-backend/src/main/java/com/lzs/mall/common/exception/GlobalExceptionHandler.java`

- [ ] **Step 1: 创建 BizException**

`mall/mall-backend/src/main/java/com/lzs/mall/common/exception/BizException.java`：

```java
package com.lzs.mall.common.exception;

import com.lzs.mall.common.result.ResultCode;
import lombok.Getter;

@Getter
public class BizException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final Integer code;

    public BizException(ResultCode rc) {
        super(rc.getMessage());
        this.code = rc.getCode();
    }

    public BizException(ResultCode rc, String message) {
        super(message);
        this.code = rc.getCode();
    }

    public BizException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}
```

- [ ] **Step 2: 创建 GlobalExceptionHandler**

`mall/mall-backend/src/main/java/com/lzs/mall/common/exception/GlobalExceptionHandler.java`：

```java
package com.lzs.mall.common.exception;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import com.lzs.mall.common.result.Result;
import com.lzs.mall.common.result.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    public Result<Void> handleBiz(BizException e) {
        log.warn("[BizException] code={}, msg={}", e.getCode(), e.getMessage());
        return Result.fail(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValid(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.joining("; "));
        log.warn("[ValidationException] {}", msg);
        return Result.fail(ResultCode.PARAM_INVALID, msg);
    }

    @ExceptionHandler(BindException.class)
    public Result<Void> handleBind(BindException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        log.warn("[BindException] {}", msg);
        return Result.fail(ResultCode.PARAM_INVALID, msg);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public Result<Void> handleConstraint(ConstraintViolationException e) {
        String msg = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining("; "));
        log.warn("[ConstraintViolation] {}", msg);
        return Result.fail(ResultCode.PARAM_INVALID, msg);
    }

    @ExceptionHandler(NotLoginException.class)
    public Result<Void> handleNotLogin(NotLoginException e) {
        log.info("[NotLogin] type={}, msg={}", e.getType(), e.getMessage());
        return Result.fail(ResultCode.UNAUTHORIZED);
    }

    @ExceptionHandler(NotPermissionException.class)
    public Result<Void> handleNotPermission(NotPermissionException e) {
        log.warn("[NotPermission] perm={}", e.getMessage());
        return Result.fail(ResultCode.FORBIDDEN);
    }

    @ExceptionHandler(NotRoleException.class)
    public Result<Void> handleNotRole(NotRoleException e) {
        log.warn("[NotRole] role={}", e.getMessage());
        return Result.fail(ResultCode.FORBIDDEN);
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleAll(Exception e) {
        log.error("[SystemError] ", e);
        return Result.fail(ResultCode.SYSTEM_ERROR);
    }
}
```

- [ ] **Step 3: 编译**

Run: `cd D:/soft/github_project/mall/mall-backend && mvn -q compile`

Expected: BUILD SUCCESS。

- [ ] **Step 4: 提交**

```bash
cd D:/soft/github_project/mall
git add mall-backend/src/main/java/com/lzs/mall/common/exception
git commit -m "feat(common): add BizException and GlobalExceptionHandler"
```

---

## Task 6：常量 + JsonUtil

**Files:**
- Create: `mall/mall-backend/src/main/java/com/lzs/mall/common/constant/CommonConstants.java`
- Create: `mall/mall-backend/src/main/java/com/lzs/mall/common/util/JsonUtil.java`

- [ ] **Step 1: 创建常量类**

`mall/mall-backend/src/main/java/com/lzs/mall/common/constant/CommonConstants.java`：

```java
package com.lzs.mall.common.constant;

public final class CommonConstants {

    private CommonConstants() {}

    public static final String TRACE_ID = "traceId";

    public static final String SATOKEN_HEADER = "satoken";

    public static final String CART_REDIS_KEY_PREFIX = "cart:";

    public static final String ROLE_USER = "USER";
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_OPERATOR = "OPERATOR";
}
```

- [ ] **Step 2: 创建 JsonUtil**

`mall/mall-backend/src/main/java/com/lzs/mall/common/util/JsonUtil.java`：

```java
package com.lzs.mall.common.util;

import cn.hutool.json.JSONUtil;

public final class JsonUtil {

    private JsonUtil() {}

    public static String toJson(Object obj) {
        return obj == null ? null : JSONUtil.toJsonStr(obj);
    }

    public static <T> T fromJson(String json, Class<T> clazz) {
        return json == null ? null : JSONUtil.toBean(json, clazz);
    }
}
```

- [ ] **Step 3: 编译**

Run: `cd D:/soft/github_project/mall/mall-backend && mvn -q compile`

Expected: BUILD SUCCESS。

- [ ] **Step 4: 提交**

```bash
cd D:/soft/github_project/mall
git add mall-backend/src/main/java/com/lzs/mall/common/constant mall-backend/src/main/java/com/lzs/mall/common/util
git commit -m "feat(common): add constants and json util"
```

---

## Task 7：MetaObjectHandler 五常字段自动填充

**Files:**
- Create: `mall/mall-backend/src/main/java/com/lzs/mall/common/mybatis/MetaObjectHandlerImpl.java`

- [ ] **Step 1: 创建实现**

`mall/mall-backend/src/main/java/com/lzs/mall/common/mybatis/MetaObjectHandlerImpl.java`：

```java
package com.lzs.mall.common.mybatis;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
public class MetaObjectHandlerImpl implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();
        this.strictInsertFill(metaObject, "gmtCreate", LocalDateTime.class, now);
        this.strictInsertFill(metaObject, "gmtModified", LocalDateTime.class, now);
        this.strictInsertFill(metaObject, "creator", Long.class, currentUserId());
        this.strictInsertFill(metaObject, "modifier", Long.class, currentUserId());
        this.strictInsertFill(metaObject, "isDeleted", Integer.class, 0);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        this.strictUpdateFill(metaObject, "gmtModified", LocalDateTime.class, LocalDateTime.now());
        this.strictUpdateFill(metaObject, "modifier", Long.class, currentUserId());
    }

    private Long currentUserId() {
        try {
            if (StpUtil.isLogin()) {
                return StpUtil.getLoginIdAsLong();
            }
        } catch (Exception ignore) {
        }
        return null;
    }
}
```

- [ ] **Step 2: 编译**

Run: `cd D:/soft/github_project/mall/mall-backend && mvn -q compile`

Expected: BUILD SUCCESS。

- [ ] **Step 3: 提交**

```bash
cd D:/soft/github_project/mall
git add mall-backend/src/main/java/com/lzs/mall/common/mybatis
git commit -m "feat(common): add MetaObjectHandler for audit fields auto-fill"
```

---

## Task 8：MyBatis-Plus 配置

**Files:**
- Create: `mall/mall-backend/src/main/java/com/lzs/mall/common/config/MybatisPlusConfig.java`

- [ ] **Step 1: 创建配置**

`mall/mall-backend/src/main/java/com/lzs/mall/common/config/MybatisPlusConfig.java`：

```java
package com.lzs.mall.common.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MybatisPlusConfig {

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());
        return interceptor;
    }
}
```

- [ ] **Step 2: 编译**

Run: `cd D:/soft/github_project/mall/mall-backend && mvn -q compile`

Expected: BUILD SUCCESS。

- [ ] **Step 3: 提交**

```bash
cd D:/soft/github_project/mall
git add mall-backend/src/main/java/com/lzs/mall/common/config/MybatisPlusConfig.java
git commit -m "feat(common): add MyBatis-Plus interceptors (pagination + optimistic lock)"
```

---

## Task 9：Sa-Token 配置

**Files:**
- Create: `mall/mall-backend/src/main/java/com/lzs/mall/common/config/SaTokenConfig.java`

- [ ] **Step 1: 创建配置**

`mall/mall-backend/src/main/java/com/lzs/mall/common/config/SaTokenConfig.java`：

```java
package com.lzs.mall.common.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor())
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/health",
                        "/api/v1/users/register",
                        "/api/v1/users/login",
                        "/doc.html",
                        "/v3/api-docs/**",
                        "/swagger-ui/**",
                        "/swagger-resources/**",
                        "/webjars/**",
                        "/favicon.ico"
                );
    }
}
```

注：此处不在拦截器里做 `@SaCheckLogin`；登录校验由各 Controller 方法用注解控制。该拦截器仅为接入 Sa-Token 框架。

- [ ] **Step 2: 编译**

Run: `cd D:/soft/github_project/mall/mall-backend && mvn -q compile`

Expected: BUILD SUCCESS。

- [ ] **Step 3: 提交**

```bash
cd D:/soft/github_project/mall
git add mall-backend/src/main/java/com/lzs/mall/common/config/SaTokenConfig.java
git commit -m "feat(common): add Sa-Token interceptor with public path whitelist"
```

---

## Task 10：Knife4j 配置

**Files:**
- Create: `mall/mall-backend/src/main/java/com/lzs/mall/common/config/Knife4jConfig.java`

- [ ] **Step 1: 创建配置**

`mall/mall-backend/src/main/java/com/lzs/mall/common/config/Knife4jConfig.java`：

```java
package com.lzs.mall.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfig {

    private static final String SECURITY_NAME = "satoken";

    @Bean
    public OpenAPI mallOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Mall API")
                        .description("商城项目接口文档")
                        .version("v1"))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_NAME))
                .schemaRequirement(SECURITY_NAME, new SecurityScheme()
                        .type(SecurityScheme.Type.APIKEY)
                        .in(SecurityScheme.In.HEADER)
                        .name("satoken"));
    }
}
```

- [ ] **Step 2: 编译**

Run: `cd D:/soft/github_project/mall/mall-backend && mvn -q compile`

Expected: BUILD SUCCESS。

- [ ] **Step 3: 提交**

```bash
cd D:/soft/github_project/mall
git add mall-backend/src/main/java/com/lzs/mall/common/config/Knife4jConfig.java
git commit -m "feat(common): add Knife4j OpenAPI config with satoken header"
```

---

## Task 11：Redis 序列化配置

**Files:**
- Create: `mall/mall-backend/src/main/java/com/lzs/mall/common/config/RedisConfig.java`

- [ ] **Step 1: 创建配置**

`mall/mall-backend/src/main/java/com/lzs/mall/common/config/RedisConfig.java`：

```java
package com.lzs.mall.common.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory cf) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(cf);

        StringRedisSerializer keySerializer = new StringRedisSerializer();
        Jackson2JsonRedisSerializer<Object> valueSerializer = new Jackson2JsonRedisSerializer<>(Object.class);

        ObjectMapper om = new ObjectMapper();
        om.registerModule(new JavaTimeModule());
        om.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        om.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        om.activateDefaultTyping(LaissezFaireSubTypeValidator.instance,
                ObjectMapper.DefaultTyping.NON_FINAL);
        valueSerializer.setObjectMapper(om);

        template.setKeySerializer(keySerializer);
        template.setHashKeySerializer(keySerializer);
        template.setValueSerializer(valueSerializer);
        template.setHashValueSerializer(valueSerializer);
        template.afterPropertiesSet();
        return template;
    }
}
```

- [ ] **Step 2: 编译**

Run: `cd D:/soft/github_project/mall/mall-backend && mvn -q compile`

Expected: BUILD SUCCESS。

- [ ] **Step 3: 提交**

```bash
cd D:/soft/github_project/mall
git add mall-backend/src/main/java/com/lzs/mall/common/config/RedisConfig.java
git commit -m "feat(common): add RedisTemplate with Jackson serializer"
```

---

## Task 12：MinIO 配置

**Files:**
- Create: `mall/mall-backend/src/main/java/com/lzs/mall/common/config/MinioConfig.java`

- [ ] **Step 1: 创建配置**

`mall/mall-backend/src/main/java/com/lzs/mall/common/config/MinioConfig.java`：

```java
package com.lzs.mall.common.config;

import io.minio.MinioClient;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "minio")
public class MinioConfig {

    private String endpoint;
    private String accessKey;
    private String secretKey;
    private String bucket;

    @Bean
    public MinioClient minioClient() {
        return MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
    }
}
```

- [ ] **Step 2: 编译**

Run: `cd D:/soft/github_project/mall/mall-backend && mvn -q compile`

Expected: BUILD SUCCESS。

- [ ] **Step 3: 提交**

```bash
cd D:/soft/github_project/mall
git add mall-backend/src/main/java/com/lzs/mall/common/config/MinioConfig.java
git commit -m "feat(common): add MinIO client config bean"
```

---

## Task 13：WebMvc CORS 配置 + TraceId 过滤器

**Files:**
- Create: `mall/mall-backend/src/main/java/com/lzs/mall/common/config/WebMvcConfig.java`
- Create: `mall/mall-backend/src/main/java/com/lzs/mall/common/interceptor/TraceIdFilter.java`

- [ ] **Step 1: TraceId 过滤器**

`mall/mall-backend/src/main/java/com/lzs/mall/common/interceptor/TraceIdFilter.java`：

```java
package com.lzs.mall.common.interceptor;

import cn.hutool.core.lang.UUID;
import com.lzs.mall.common.constant.CommonConstants;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Order(1)
@Component
public class TraceIdFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        String traceId = UUID.fastUUID().toString(true);
        MDC.put(CommonConstants.TRACE_ID, traceId);
        try {
            if (res instanceof HttpServletResponse) {
                ((HttpServletResponse) res).setHeader("X-Trace-Id", traceId);
            }
            chain.doFilter(req, res);
        } finally {
            MDC.remove(CommonConstants.TRACE_ID);
        }
    }
}
```

- [ ] **Step 2: WebMvcConfig**

`mall/mall-backend/src/main/java/com/lzs/mall/common/config/WebMvcConfig.java`：

```java
package com.lzs.mall.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("http://localhost:5173", "http://localhost:5174")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders("X-Trace-Id", "satoken")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
```

- [ ] **Step 3: 编译**

Run: `cd D:/soft/github_project/mall/mall-backend && mvn -q compile`

Expected: BUILD SUCCESS。

- [ ] **Step 4: 提交**

```bash
cd D:/soft/github_project/mall
git add mall-backend/src/main/java/com/lzs/mall/common/config/WebMvcConfig.java mall-backend/src/main/java/com/lzs/mall/common/interceptor/TraceIdFilter.java
git commit -m "feat(common): add CORS config and TraceId filter"
```

---

## Task 14：application.yml + application-dev.yml

**Files:**
- Create: `mall/mall-backend/src/main/resources/application.yml`
- Create: `mall/mall-backend/src/main/resources/application-dev.yml`

- [ ] **Step 1: application.yml**

`mall/mall-backend/src/main/resources/application.yml`：

```yaml
server:
  port: 8080
  servlet:
    context-path: /api/v1

spring:
  profiles:
    active: dev
  application:
    name: mall-backend
  jackson:
    date-format: yyyy-MM-dd HH:mm:ss
    time-zone: GMT+8

mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
  global-config:
    db-config:
      id-type: auto
      logic-delete-field: isDeleted
      logic-delete-value: 1
      logic-not-delete-value: 0
  mapper-locations: classpath*:/mapper/**/*.xml
  type-aliases-package: com.lzs.mall.**.entity

sa-token:
  token-name: satoken
  timeout: 2592000
  active-timeout: -1
  is-concurrent: true
  is-share: false
  token-style: uuid
  is-log: false
  is-read-cookie: false
  is-read-header: true

springdoc:
  swagger-ui:
    path: /swagger-ui.html
    tags-sorter: alpha
    operations-sorter: alpha
  api-docs:
    path: /v3/api-docs
  group-configs:
    - group: default
      paths-to-match: /**
      packages-to-scan: com.lzs.mall

knife4j:
  enable: true
  setting:
    language: zh_cn
```

- [ ] **Step 2: application-dev.yml**

`mall/mall-backend/src/main/resources/application-dev.yml`：

```yaml
spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/mall?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=GMT%2B8&allowPublicKeyRetrieval=true
    username: root
    password: root
  data:
    redis:
      host: localhost
      port: 6379
      database: 0
      timeout: 3000ms

minio:
  endpoint: http://localhost:9000
  access-key: minioadmin
  secret-key: minioadmin
  bucket: mall

logging:
  level:
    root: INFO
    com.lzs.mall: DEBUG
```

注：`spring.data.redis` 是 SB 2.7+ 的新前缀；老前缀 `spring.redis` 也兼容。本项目用新前缀。

- [ ] **Step 3: 提交**

```bash
cd D:/soft/github_project/mall
git add mall-backend/src/main/resources/application.yml mall-backend/src/main/resources/application-dev.yml
git commit -m "chore: add application yml (main + dev profile)"
```

---

## Task 15：logback-spring.xml

**Files:**
- Create: `mall/mall-backend/src/main/resources/logback-spring.xml`

- [ ] **Step 1: 写入配置**

`mall/mall-backend/src/main/resources/logback-spring.xml`：

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <property name="LOG_PATTERN"
              value="%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] [%X{traceId}] %-5level %logger{36} - %msg%n"/>
    <property name="LOG_DIR" value="./logs"/>

    <appender name="STDOUT" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>${LOG_PATTERN}</pattern>
            <charset>UTF-8</charset>
        </encoder>
    </appender>

    <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>${LOG_DIR}/mall.log</file>
        <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
            <fileNamePattern>${LOG_DIR}/mall.%d{yyyy-MM-dd}.%i.log</fileNamePattern>
            <maxFileSize>50MB</maxFileSize>
            <maxHistory>30</maxHistory>
            <totalSizeCap>2GB</totalSizeCap>
        </rollingPolicy>
        <encoder>
            <pattern>${LOG_PATTERN}</pattern>
            <charset>UTF-8</charset>
        </encoder>
    </appender>

    <root level="INFO">
        <appender-ref ref="STDOUT"/>
        <appender-ref ref="FILE"/>
    </root>
</configuration>
```

- [ ] **Step 2: 提交**

```bash
cd D:/soft/github_project/mall
git add mall-backend/src/main/resources/logback-spring.xml
git commit -m "chore: add logback config with traceId pattern"
```

---

## Task 16：DB init.sql（全部表）

**Files:**
- Create: `mall/mall-backend/src/main/resources/db/init.sql`

- [ ] **Step 1: 创建建表脚本**

`mall/mall-backend/src/main/resources/db/init.sql`：

```sql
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

INSERT INTO ums_role (id, name, code, description) VALUES
  (1, '管理员',   'ADMIN',    '系统管理员'),
  (2, '运营',     'OPERATOR', '运营人员'),
  (3, '普通用户', 'USER',     '普通注册用户');

-- 默认管理员账号 admin/123456（BCrypt(\$2a\$10\$...) 由 P1 注册逻辑写入，本 SQL 不预置密码）
```

注：管理员账号密码在 P1 用户模块完成后由初始化数据补充。本 SQL 仅建表 + 角色种子数据。

- [ ] **Step 2: 提交**

```bash
cd D:/soft/github_project/mall
git add mall-backend/src/main/resources/db/init.sql
git commit -m "feat(db): add init.sql with all tables (ums/pms/oms/sys) and audit fields"
```

---

## Task 17：上下文加载测试 + 后端冒烟

**Files:**
- Create: `mall/mall-backend/src/test/java/com/lzs/mall/MallApplicationTests.java`

- [ ] **Step 1: 创建测试**

`mall/mall-backend/src/test/java/com/lzs/mall/MallApplicationTests.java`：

```java
package com.lzs.mall;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

@SpringBootTest(properties = {
        "spring.data.redis.host=localhost",
        "spring.data.redis.port=6379"
})
class MallApplicationTests {

    @TestConfiguration
    static class TestDsConfig {
        @Bean
        @Primary
        public DataSource dataSource() {
            return new EmbeddedDatabaseBuilder()
                    .setType(EmbeddedDatabaseType.H2)
                    .build();
        }
    }

    @Test
    void contextLoads() {
    }
}
```

注：仅验证 Spring 容器装配成功，不依赖真实 MySQL/Redis。Redis 用 lettuce 默认懒连接，无 Redis 服务也不阻塞容器启动。

- [ ] **Step 2: 加入 H2 测试依赖**

修改 `mall/mall-backend/pom.xml`，在 `<dependencies>` 末尾追加（test scope）：

```xml
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>test</scope>
        </dependency>
```

- [ ] **Step 3: 运行测试**

Run: `cd D:/soft/github_project/mall/mall-backend && mvn -q test -Dtest=MallApplicationTests`

Expected: BUILD SUCCESS。

- [ ] **Step 4: 提交**

```bash
cd D:/soft/github_project/mall
git add mall-backend/src/test/java/com/lzs/mall/MallApplicationTests.java mall-backend/pom.xml
git commit -m "test: add context-load smoke test with H2 in-memory db"
```

---

## Task 18：前端 portal 工程脚手架

**Files:**
- Create: `mall/mall-portal-web/package.json`
- Create: `mall/mall-portal-web/vite.config.ts`
- Create: `mall/mall-portal-web/tsconfig.json`
- Create: `mall/mall-portal-web/tsconfig.node.json`
- Create: `mall/mall-portal-web/index.html`
- Create: `mall/mall-portal-web/.env.development`
- Create: `mall/mall-portal-web/src/main.ts`
- Create: `mall/mall-portal-web/src/App.vue`
- Create: `mall/mall-portal-web/src/router/index.ts`
- Create: `mall/mall-portal-web/src/stores/index.ts`
- Create: `mall/mall-portal-web/src/utils/request.ts`
- Create: `mall/mall-portal-web/src/utils/auth.ts`
- Create: `mall/mall-portal-web/src/types/api.ts`
- Create: `mall/mall-portal-web/src/api/health.ts`
- Create: `mall/mall-portal-web/src/views/Login.vue`
- Create: `mall/mall-portal-web/src/views/Home.vue`
- Create: `mall/mall-portal-web/src/styles/index.scss`

- [ ] **Step 1: package.json**

`mall/mall-portal-web/package.json`：

```json
{
  "name": "mall-portal-web",
  "private": true,
  "version": "0.0.1",
  "type": "module",
  "scripts": {
    "dev": "vite --port 5173",
    "build": "vue-tsc -b && vite build",
    "preview": "vite preview"
  },
  "dependencies": {
    "axios": "^1.6.7",
    "element-plus": "^2.6.0",
    "pinia": "^2.1.7",
    "vue": "^3.4.21",
    "vue-router": "^4.3.0",
    "@vueuse/core": "^10.9.0"
  },
  "devDependencies": {
    "@types/node": "^20.11.30",
    "@vitejs/plugin-vue": "^5.0.4",
    "sass": "^1.71.1",
    "typescript": "^5.4.3",
    "vite": "^5.1.6",
    "vue-tsc": "^2.0.6"
  }
}
```

- [ ] **Step 2: vite.config.ts**

`mall/mall-portal-web/vite.config.ts`：

```ts
import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';
import path from 'path';

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: { '@': path.resolve(__dirname, 'src') }
  },
  server: {
    port: 5173,
    proxy: {
      '/api/v1': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
});
```

- [ ] **Step 3: tsconfig.json**

`mall/mall-portal-web/tsconfig.json`：

```json
{
  "compilerOptions": {
    "target": "ES2020",
    "module": "ESNext",
    "moduleResolution": "bundler",
    "strict": true,
    "jsx": "preserve",
    "esModuleInterop": true,
    "skipLibCheck": true,
    "resolveJsonModule": true,
    "isolatedModules": true,
    "useDefineForClassFields": true,
    "lib": ["ES2020", "DOM", "DOM.Iterable"],
    "baseUrl": ".",
    "paths": { "@/*": ["src/*"] }
  },
  "include": ["src/**/*.ts", "src/**/*.tsx", "src/**/*.vue"],
  "references": [{ "path": "./tsconfig.node.json" }]
}
```

- [ ] **Step 4: tsconfig.node.json**

`mall/mall-portal-web/tsconfig.node.json`：

```json
{
  "compilerOptions": {
    "composite": true,
    "module": "ESNext",
    "moduleResolution": "bundler",
    "allowSyntheticDefaultImports": true
  },
  "include": ["vite.config.ts"]
}
```

- [ ] **Step 5: index.html**

`mall/mall-portal-web/index.html`：

```html
<!doctype html>
<html lang="zh-CN">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Mall 商城</title>
  </head>
  <body>
    <div id="app"></div>
    <script type="module" src="/src/main.ts"></script>
  </body>
</html>
```

- [ ] **Step 6: .env.development**

`mall/mall-portal-web/.env.development`：

```env
VITE_API_BASE=/api/v1
```

- [ ] **Step 7: src/main.ts**

`mall/mall-portal-web/src/main.ts`：

```ts
import { createApp } from 'vue';
import { createPinia } from 'pinia';
import ElementPlus from 'element-plus';
import 'element-plus/dist/index.css';
import App from './App.vue';
import router from './router';
import './styles/index.scss';

const app = createApp(App);
app.use(createPinia());
app.use(router);
app.use(ElementPlus);
app.mount('#app');
```

- [ ] **Step 8: src/App.vue**

`mall/mall-portal-web/src/App.vue`：

```vue
<template>
  <router-view />
</template>

<script setup lang="ts"></script>
```

- [ ] **Step 9: src/router/index.ts**

`mall/mall-portal-web/src/router/index.ts`：

```ts
import { createRouter, createWebHistory } from 'vue-router';
import Home from '@/views/Home.vue';
import Login from '@/views/Login.vue';

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'home', component: Home },
    { path: '/login', name: 'login', component: Login }
  ]
});

export default router;
```

- [ ] **Step 10: src/stores/index.ts**

`mall/mall-portal-web/src/stores/index.ts`：

```ts
export {};
```

- [ ] **Step 11: src/utils/auth.ts**

`mall/mall-portal-web/src/utils/auth.ts`：

```ts
const KEY = 'satoken';

export function getToken(): string | null {
  return localStorage.getItem(KEY);
}

export function setToken(token: string): void {
  localStorage.setItem(KEY, token);
}

export function clearToken(): void {
  localStorage.removeItem(KEY);
}
```

- [ ] **Step 12: src/types/api.ts**

`mall/mall-portal-web/src/types/api.ts`：

```ts
export interface Result<T> {
  code: number;
  message: string;
  data: T;
  traceId?: string;
  timestamp?: number;
}

export interface PageVO<T> {
  records: T[];
  total: number;
  pageNum: number;
  pageSize: number;
  pages: number;
}
```

- [ ] **Step 13: src/utils/request.ts**

`mall/mall-portal-web/src/utils/request.ts`：

```ts
import axios, { type AxiosInstance, type AxiosRequestConfig } from 'axios';
import { ElMessage } from 'element-plus';
import { clearToken, getToken } from './auth';
import type { Result } from '@/types/api';

const request: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE,
  timeout: 15000
});

request.interceptors.request.use((config) => {
  const token = getToken();
  if (token) {
    config.headers.set('satoken', token);
  }
  return config;
});

request.interceptors.response.use(
  (response) => {
    const body = response.data as Result<unknown>;
    if (body.code === 0) {
      return response;
    }
    if (body.code === 40100) {
      clearToken();
      ElMessage.error('请登录');
      window.location.href = '/login';
      return Promise.reject(body);
    }
    if (body.code === 40300) {
      ElMessage.error('无权限');
      return Promise.reject(body);
    }
    ElMessage.error(body.message || '请求失败');
    return Promise.reject(body);
  },
  (error) => {
    ElMessage.error(error.message || '网络异常');
    return Promise.reject(error);
  }
);

export async function http<T>(config: AxiosRequestConfig): Promise<T> {
  const res = await request.request<Result<T>>(config);
  return res.data.data;
}

export default request;
```

- [ ] **Step 14: src/api/health.ts**

`mall/mall-portal-web/src/api/health.ts`：

```ts
import { http } from '@/utils/request';

export interface HealthVO {
  status: string;
  service: string;
  timestamp: number;
}

export function getHealth(): Promise<HealthVO> {
  return http<HealthVO>({ url: '/health', method: 'GET' });
}
```

- [ ] **Step 15: src/views/Login.vue**

`mall/mall-portal-web/src/views/Login.vue`：

```vue
<template>
  <div class="login-page">
    <h2>用户登录（占位）</h2>
    <p>P1 用户模块完成后接入实际登录。</p>
  </div>
</template>

<script setup lang="ts"></script>

<style scoped>
.login-page { padding: 40px; text-align: center; }
</style>
```

- [ ] **Step 16: src/views/Home.vue**

`mall/mall-portal-web/src/views/Home.vue`：

```vue
<template>
  <div class="home">
    <h1>Mall Portal</h1>
    <el-button type="primary" @click="ping">检查后端</el-button>
    <pre v-if="result">{{ result }}</pre>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { getHealth, type HealthVO } from '@/api/health';

const result = ref<HealthVO | null>(null);

async function ping() {
  result.value = await getHealth();
}
</script>

<style scoped>
.home { padding: 40px; }
pre { background: #f5f5f5; padding: 12px; }
</style>
```

- [ ] **Step 17: src/styles/index.scss**

`mall/mall-portal-web/src/styles/index.scss`：

```scss
html, body, #app {
  margin: 0;
  padding: 0;
  height: 100%;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
}
```

- [ ] **Step 18: 安装与构建验证**

Run: `cd D:/soft/github_project/mall/mall-portal-web && npm install`

Expected: 退出码 0。

Run: `cd D:/soft/github_project/mall/mall-portal-web && npm run build`

Expected: 输出 `dist/` 目录，无 TS 错误。

- [ ] **Step 19: 提交**

```bash
cd D:/soft/github_project/mall
git add mall-portal-web/
git commit -m "feat(portal-web): scaffold Vue3+Vite+Element Plus with health check page"
```

注：`node_modules/` 由根 `.gitignore` 排除。

---

## Task 19：前端 admin 工程脚手架（与 portal 同结构，端口 5174）

**Files:**
- Create: `mall/mall-admin-web/package.json`
- Create: `mall/mall-admin-web/vite.config.ts`
- Create: `mall/mall-admin-web/tsconfig.json`
- Create: `mall/mall-admin-web/tsconfig.node.json`
- Create: `mall/mall-admin-web/index.html`
- Create: `mall/mall-admin-web/.env.development`
- Create: `mall/mall-admin-web/src/main.ts`
- Create: `mall/mall-admin-web/src/App.vue`
- Create: `mall/mall-admin-web/src/router/index.ts`
- Create: `mall/mall-admin-web/src/stores/index.ts`
- Create: `mall/mall-admin-web/src/utils/request.ts`
- Create: `mall/mall-admin-web/src/utils/auth.ts`
- Create: `mall/mall-admin-web/src/types/api.ts`
- Create: `mall/mall-admin-web/src/api/health.ts`
- Create: `mall/mall-admin-web/src/views/Login.vue`
- Create: `mall/mall-admin-web/src/views/Dashboard.vue`
- Create: `mall/mall-admin-web/src/styles/index.scss`

- [ ] **Step 1: package.json**

`mall/mall-admin-web/package.json`：

```json
{
  "name": "mall-admin-web",
  "private": true,
  "version": "0.0.1",
  "type": "module",
  "scripts": {
    "dev": "vite --port 5174",
    "build": "vue-tsc -b && vite build",
    "preview": "vite preview"
  },
  "dependencies": {
    "axios": "^1.6.7",
    "element-plus": "^2.6.0",
    "pinia": "^2.1.7",
    "vue": "^3.4.21",
    "vue-router": "^4.3.0",
    "@vueuse/core": "^10.9.0"
  },
  "devDependencies": {
    "@types/node": "^20.11.30",
    "@vitejs/plugin-vue": "^5.0.4",
    "sass": "^1.71.1",
    "typescript": "^5.4.3",
    "vite": "^5.1.6",
    "vue-tsc": "^2.0.6"
  }
}
```

- [ ] **Step 2: vite.config.ts**

`mall/mall-admin-web/vite.config.ts`：

```ts
import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';
import path from 'path';

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: { '@': path.resolve(__dirname, 'src') }
  },
  server: {
    port: 5174,
    proxy: {
      '/api/v1': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
});
```

- [ ] **Step 3: tsconfig.json**

同 portal 的 `tsconfig.json`（内容完全相同，复制即可）：

```json
{
  "compilerOptions": {
    "target": "ES2020",
    "module": "ESNext",
    "moduleResolution": "bundler",
    "strict": true,
    "jsx": "preserve",
    "esModuleInterop": true,
    "skipLibCheck": true,
    "resolveJsonModule": true,
    "isolatedModules": true,
    "useDefineForClassFields": true,
    "lib": ["ES2020", "DOM", "DOM.Iterable"],
    "baseUrl": ".",
    "paths": { "@/*": ["src/*"] }
  },
  "include": ["src/**/*.ts", "src/**/*.tsx", "src/**/*.vue"],
  "references": [{ "path": "./tsconfig.node.json" }]
}
```

- [ ] **Step 4: tsconfig.node.json**

```json
{
  "compilerOptions": {
    "composite": true,
    "module": "ESNext",
    "moduleResolution": "bundler",
    "allowSyntheticDefaultImports": true
  },
  "include": ["vite.config.ts"]
}
```

- [ ] **Step 5: index.html**

```html
<!doctype html>
<html lang="zh-CN">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Mall Admin 后台</title>
  </head>
  <body>
    <div id="app"></div>
    <script type="module" src="/src/main.ts"></script>
  </body>
</html>
```

- [ ] **Step 6: .env.development**

```env
VITE_API_BASE=/api/v1
```

- [ ] **Step 7: main.ts / App.vue / router / stores / utils / types / api**

`src/main.ts`：

```ts
import { createApp } from 'vue';
import { createPinia } from 'pinia';
import ElementPlus from 'element-plus';
import 'element-plus/dist/index.css';
import App from './App.vue';
import router from './router';
import './styles/index.scss';

const app = createApp(App);
app.use(createPinia());
app.use(router);
app.use(ElementPlus);
app.mount('#app');
```

`src/App.vue`：

```vue
<template>
  <router-view />
</template>

<script setup lang="ts"></script>
```

`src/router/index.ts`：

```ts
import { createRouter, createWebHistory } from 'vue-router';
import Dashboard from '@/views/Dashboard.vue';
import Login from '@/views/Login.vue';

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'dashboard', component: Dashboard },
    { path: '/login', name: 'login', component: Login }
  ]
});

export default router;
```

`src/stores/index.ts`：

```ts
export {};
```

`src/utils/auth.ts`、`src/utils/request.ts`、`src/types/api.ts`、`src/api/health.ts`：与 portal 完全相同，复制内容（见 Task 18 Step 11~14）。

- [ ] **Step 8: views**

`src/views/Login.vue`：

```vue
<template>
  <div class="login-page">
    <h2>后台登录（占位）</h2>
    <p>P1 用户模块完成后接入。</p>
  </div>
</template>

<script setup lang="ts"></script>

<style scoped>
.login-page { padding: 40px; text-align: center; }
</style>
```

`src/views/Dashboard.vue`：

```vue
<template>
  <div class="dashboard">
    <h1>Mall Admin Dashboard</h1>
    <el-button type="primary" @click="ping">检查后端</el-button>
    <pre v-if="result">{{ result }}</pre>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { getHealth, type HealthVO } from '@/api/health';

const result = ref<HealthVO | null>(null);

async function ping() {
  result.value = await getHealth();
}
</script>

<style scoped>
.dashboard { padding: 40px; }
pre { background: #f5f5f5; padding: 12px; }
</style>
```

- [ ] **Step 9: styles**

`src/styles/index.scss`：

```scss
html, body, #app {
  margin: 0;
  padding: 0;
  height: 100%;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
}
```

- [ ] **Step 10: 安装与构建验证**

Run: `cd D:/soft/github_project/mall/mall-admin-web && npm install`

Expected: 退出码 0。

Run: `cd D:/soft/github_project/mall/mall-admin-web && npm run build`

Expected: 输出 `dist/`，无 TS 错误。

- [ ] **Step 11: 提交**

```bash
cd D:/soft/github_project/mall
git add mall-admin-web/
git commit -m "feat(admin-web): scaffold Vue3+Vite+Element Plus with health check page"
```

---

## Task 20：端到端冒烟（需本地 MySQL/Redis）

> 此 Task 是**手工验证**步骤，subagent 执行时跳过 Step 1-3，仅 Step 4 写文档。

- [ ] **Step 1: 启动 MySQL，执行 init.sql**

```bash
mysql -uroot -proot < D:/soft/github_project/mall/mall-backend/src/main/resources/db/init.sql
```

Expected: 库 `mall` 创建，所有表存在。

- [ ] **Step 2: 启动后端**

```bash
cd D:/soft/github_project/mall/mall-backend && mvn spring-boot:run
```

Expected: 端口 8080 监听；日志含 `Started MallApplication`。

打开 `http://localhost:8080/api/v1/health` → 返回 `{"code":0,"message":"ok","data":{"status":"UP",...}}`。

打开 `http://localhost:8080/api/v1/doc.html` → Knife4j 文档可见，含"健康检查"分组。

- [ ] **Step 3: 启动前端**

```bash
cd D:/soft/github_project/mall/mall-portal-web && npm run dev
cd D:/soft/github_project/mall/mall-admin-web  && npm run dev
```

打开 `http://localhost:5173` → 点"检查后端"→ 显示后端 JSON。
打开 `http://localhost:5174` → 同上。

- [ ] **Step 4: 写 README 更新**

修改 `mall/README.md`：

```markdown
# mall

商场项目（学习/作品集级单店铺）。

## 目录
- `mall-backend/` — Spring Boot 2.7 后端
- `mall-portal-web/` — Vue3 用户端
- `mall-admin-web/` — Vue3 后台（管理员 + 运营）
- `docs/superpowers/specs/` — 设计文档
- `docs/superpowers/plans/` — 实施计划

## 本地启动
依赖：JDK 8、Maven 3.6+、MySQL 8、Redis 6+、MinIO、Node 18+。

```bash
# 数据库初始化
mysql -uroot -proot < mall-backend/src/main/resources/db/init.sql

# 后端
cd mall-backend && mvn spring-boot:run

# 前端用户端
cd mall-portal-web && npm install && npm run dev

# 前端后台
cd mall-admin-web && npm install && npm run dev
```

打开：
- 后端 API：http://localhost:8080/api/v1/health
- Knife4j：http://localhost:8080/api/v1/doc.html
- 用户端：http://localhost:5173
- 后台：http://localhost:5174
```

- [ ] **Step 5: 提交**

```bash
cd D:/soft/github_project/mall
git add README.md
git commit -m "docs: update README with quickstart"
```

---

## 自审

### 1. Spec 覆盖（P0 范围）
| Spec 章节 | P0 任务 |
|----------|---------|
| §1 技术栈 | Task 2（pom）、Task 18/19（前端 package.json）|
| §3 后端目录 `common/*` | Task 3-13 |
| §4 阿里规约（五常字段自动填充） | Task 7 |
| §5 DB 全表 | Task 16 |
| §7 Result/异常 | Task 4-5 |
| §9 前端两工程 | Task 18-19 |
| §10 本地运行 | Task 20 + README |

### 2. 占位符扫描
- 无 TBD/TODO。
- 管理员账号密码留待 P1（已显式标注）。
- `stores/index.ts` 仅 `export {}` 占位（避免空文件报错），P1 起接入实际 store。

### 3. 类型/命名一致性
- `Result.fail(ResultCode, ...)` 三个重载签名贯穿。
- `gmtCreate/gmtModified/creator/modifier/isDeleted` 字段名前后一致。
- Sa-Token 头名常量 `SATOKEN_HEADER="satoken"` 与 yml `sa-token.token-name=satoken` 与前端 `request.ts` 一致。

### 4. 已知遗留事项（非本 P0 范围）
- 操作日志 AOP（`@LogOperation`）：留到 P9 `system` 模块统一实现。
- `aspect/interceptor` 空目录占位：当前不创建，P9 自然加入。

---

## 执行交接

**Plan complete and saved to `D:/soft/github_project/mall/docs/superpowers/plans/2026-05-21-p0-scaffolding.md`. Two execution options:**

**1. Subagent-Driven (recommended)** — 主线程每 task 派一个 fresh subagent；caveman 输出压缩 ~60% token；两段式 review。

**2. Inline Execution** — 当前会话内 executing-plans 批量跑，checkpoint review。

**选哪个？**
