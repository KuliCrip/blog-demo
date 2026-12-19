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

## AI 能力
- `POST /ai/summary`：传入文章内容，调用大模型 API 生成摘要
- `POST /articles/{id}/summary`：根据文章 id 生成摘要并持久化到 `article.summary`
- `POST /ai/ask`：极简 RAG 问答，先对文章标题/正文做关键词检索，再将检索结果拼入 Prompt，要求模型仅依据资料回答并返回引用来源

AI 相关配置通过环境变量 `AI_API_KEY` 注入，不提交真实密钥。

## 运行方式
1. 执行 `sql/schema.sql`
2. 修改 `src/main/resources/application.properties` 中的数据库账号密码
3. 启动 `BlogDemoApplication`
4. 浏览器访问 `http://localhost:8080/`

默认管理员：`admin / 123456`