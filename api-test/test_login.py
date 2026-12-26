import requests
import pytest
from conftest import BASE_URL

# 数据表：每一行就是原来的一条用例
# (发的数据, 预期状态码, 预期body键值, body里必须存在的字段)
@pytest.mark.parametrize("payload, expect_status, expect_body, must_have", [
    ({"username": "admin", "password": "123456"},
     200, {"message": "登录成功"}, ["userId"]),
    ({"username": "admin", "password": "wrong"},
     200, {"code": 401, "message": "用户名或密码错误"}, []),
    ({"username": "nobody", "password": "x"},
     200, {"code": 401, "message": "用户名或密码错误"}, []),
    ({"username": "", "password": "x"},
     400, {"code": 400, "message": "用户名不能为空"}, []),
    ({"username": "admin"},
     400, {"code": 400, "message": "密码不能为空"}, []),
    ({"username": "' OR '1'='1", "password": "x"},
     200, {"code": 401, "message": "用户名或密码错误"}, []),
])
def test_login(payload, expect_status, expect_body, must_have):
    r = requests.post(f"{BASE_URL}/login", json=payload)
    body = r.json()

    assert r.status_code == expect_status        # 第1层：面单
    for key, value in expect_body.items():       # 第2层：信里的每个键值
        assert body[key] == value
    for key in must_have:                        # 第3层：必须出现的字段
        assert key in body