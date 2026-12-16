# blog-demo

基于 Spring Boot + MyBatis + MySQL 的迷你个人博客后端实践项目，附带原生 HTML 联调页面。

## 技术栈
- Java 17
- Spring Boot 2.6.13
- MyBatis
- MySQL 8.0
- PageHelper
- 原生 HTML + Fetch

## 已实现功能
- 文章列表分页
- 文章详情 + 浏览量自增
- 文章发布（参数校验 + 统一异常处理）
- 管理员登录（HttpSession）
- 未登录发布返回 401
- 简易 HTML 页面联调

## 接口
- `GET /articles?page=1&size=5` 分页查询
- `GET /articles/{id}` 文章详情，浏览量 +1
- `POST /articles` 发布文章（需登录）
- `POST /login` 管理员登录

## 运行方式
1. 执行 `sql/schema.sql`
2. 修改 `src/main/resources/application.properties` 中的数据库账号密码
3. 启动 `BlogDemoApplication`
4. 浏览器访问 `http://localhost:8080/`

默认管理员：`admin / 123456`