# blog-demo

基于 Spring Boot + MyBatis + MySQL 的迷你个人博客后端，并配套了一套接口自动化测试（Java 集成测试 + Python pytest 框架）。

## 技术栈
- Java 17 / Spring Boot 2.6.13 / MyBatis / MySQL 8.0 / PageHelper
- 测试：JUnit 5 + MockMvc ｜ Python + pytest + Requests

## 已实现功能
- 文章列表分页、详情 + 浏览量自增
- 文章发布（参数校验 + 统一异常处理）
- 管理员登录（HttpSession），未登录发布返回 401
- 简易 HTML 页面联调

## 接口
- `GET  /articles?page=1&size=5` 分页查询
- `GET  /articles/{id}` 文章详情，浏览量 +1
- `POST /articles` 发布文章（需登录）
- `POST /login` 管理员登录

## AI 能力
- `POST /ai/summary`：调用大模型 API 生成文章摘要
- `POST /articles/{id}/summary`：生成摘要并持久化到 `article.summary`
- `POST /ai/ask`：极简 RAG 问答（关键词检索 → 拼 Prompt → 仅依据资料作答并返回来源）
- AI 配置经环境变量 `AI_API_KEY` 注入，仓库不含真实密钥

## 测试与质量保障
- **接口测试**：JUnit5 + MockMvc 覆盖登录正常/异常、鉴权（未登录 401 / 登录 200）正反场景
- **鉴权复用**：登录态以 Session 对象在多条用例间复用，鉴权用例成对验证
- **数据库副作用校验**：注入 Mapper 直接查库，验证插入/更新/自增真实落库，而非仅看接口返回
- **数据隔离**：测试类加 `@Transactional`，跑完自动回滚，不污染数据库
- **Python 接口自动化**（`api-test/`）：pytest + Requests，`@parametrize` 数据驱动 + 业务语义 `ids`、`fixture` 管理登录态与客户端

### 运行测试

```bash
# Java 集成测试
mvn test

# Python 接口自动化（需先启动项目）
cd api-test
pip install -r requirements.txt
pytest --html=report.html       # 数据驱动 + HTML 报告
```

### 已知限制
管理员密码经 BCrypt 加密存储，接口测试传明文需与库中密文匹配；当前部分依赖登录态的用例可通过 MockMvc 伪造 Session 绕过，详见测试类注释。

### 运行方式
执行 sql/schema.sql
配置 src/main/resources/application.properties 数据库账号密码
启动 BlogDemoApplication，访问 http://localhost:8080/
默认管理员：admin / 123456