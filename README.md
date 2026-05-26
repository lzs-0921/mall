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
