package com.example.blog;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class LoginControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // 真实密码已填入：123456
    private static final String ADMIN_PWD = "123456";

    // 登录并返回会话对象（你的项目用 Session 鉴权，不是 Token）
    private MockHttpSession loginAndGetSession() throws Exception {
        MvcResult result = mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"" + ADMIN_PWD + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    // ========== TC01 正常登录：先看这条能不能通 ==========
    // 注意：你的 AuthController 登录成功时返回里没有 code 字段，
    // 只有 message 和 userId，所以断言要对着真实返回写。
    @Test
    @Disabled("待确认数据库密码")
    @DisplayName("TC01 正常登录 -> 200 + 登录成功 + 返回 userId")
    void tc01_loginSuccess() throws Exception {
        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"" + ADMIN_PWD + "\"}"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("登录成功"))
                .andExpect(jsonPath("$.userId").exists());
    }

    // ========== 参数校验类：被 @Valid 拦在门口 -> HTTP 400 ==========
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "TC04 用户名为空,   ,      123,  用户名不能为空",
            "TC06 用户名纯空格, '   ', 123,  用户名不能为空"
    })
    @DisplayName("参数校验类 -> HTTP 400")
    void paramErrorCases(String caseName, String username, String password, String expectedMsg) throws Exception {
        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value(expectedMsg));
    }

    // 缺字段这条没法参数化（它是"少一个 key"而不是"值为空"），单独留一个方法
    @Test
    @DisplayName("TC05 缺少 password 字段 -> 400 + 密码不能为空")
    void tc05_passwordMissing() throws Exception {
        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("密码不能为空"));
    }

    // ========== 业务拒绝类：进到业务逻辑里被拒 -> HTTP 200 + code 401 ==========
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "TC02 密码错误,   admin,        wrong_pwd, 401",
            "TC03 用户不存在, nobody,       123,       401",
            "TC08 超长用户名, 1111111111,   123,       401"
    })
    @DisplayName("业务异常类 -> HTTP 200 + code 401")
    void businessErrorCases(String caseName, String username, String password, int expectedCode) throws Exception {
        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(expectedCode));
    }

    // TC07 单独一个方法：注入串里的引号会和 CsvSource 的引号规则打架，写成整段 JSON 最稳
    @Test
    @DisplayName("TC07 SQL 注入尝试 -> 200 + code 401，不许登录成功")
    void tc07_sqlInjection() throws Exception {
        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"' OR '1'='1\",\"password\":\"123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401));
    }

    // ========== 鉴权类：POST /articles 是唯一校验登录态的接口 ==========
    @Test
    @DisplayName("TC09 未登录创建文章 -> 401 + 请先登录")
    void tc09_createArticleWithoutLogin() throws Exception {
        mockMvc.perform(post("/articles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"测试文章\",\"content\":\"正文\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("请先登录"));
    }

    @Test
    @DisplayName("TC10 登录后创建文章 -> 200 + 发布成功，且影响 1 行")
    void tc10_createArticleWithLogin() throws Exception {
        MockHttpSession session = loginAndGetSession();

        mockMvc.perform(post("/articles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .session(session)   // 关键：把已登录的会话带上
                        .content("{\"title\":\"自动化测试文章\",\"content\":\"这是正文\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("发布成功"))
                .andExpect(jsonPath("$.affectedRows").value(1));
    }


    @Test
    @DisplayName("TC11 未登录查文章列表 -> 200（说明该接口没做鉴权，是待确认项）")
    void tc11_listArticleWithoutLogin() throws Exception {
        mockMvc.perform(get("/articles"))
                .andExpect(status().isOk());
    }
}