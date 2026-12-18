# 接口验收

## 运行集合

1. 准备独立的 MySQL 8 空库，依次执行 [schema.sql](../../database/schema.sql) 和 [seed.sql](../../database/seed.sql)。按 [启动说明](../../README.md) 将后端连接到这个库。测试会创建模拟账号、场地和讲座，并保留操作历史。
2. 将 [T29.postman_collection.json](T29.postman_collection.json) 导入 Postman。集合内置 `baseUrl` 和公开教学口令 `demoPassword`，默认访问本机 8080 端口。仅在模拟环境使用。
3. 在 Runner 中选择整个集合，顺序执行一次，不设额外延迟。脚本自动登录、读取本轮编号并等待各时间窗口，约需一分钟。客户端与服务器时钟应一致。单独执行中途的请求会缺少运行变量。
4. 如果设备响应较慢错过签到窗口，重新执行完整集合。每次使用唯一名称创建新数据，无需更改系统时间。

安装 Newman 后也可从项目根目录执行以下命令。示例将单个脚本超时设为 40 秒，以容纳真实时间窗口。

```sh
newman run docs/api-test/T29.postman_collection.json --timeout-script 40000 --bail
```

## 测试依据

| 文件 | 用途 |
|---|---|
| [OpenAPI](../api-doc/t29.openapi.json) | 开发环境从 `/v3/api-docs` 导出，服务器地址规范为本机默认端口 |
| [Newman 结果](newman-report.json) | Postman Collection SDK 导出的集合，由 Newman 6.2.1 执行。保留各请求路径、状态、断言名称及结果 |
| [HTTP 结果](http-report.json) | 独立运行 [Python 脚本](../../scripts/smoke_test.py) 的完整流程，记录预期状态、实际状态、业务码及是否通过 |
| [后端测试摘要](maven-report.json) | 从 Maven Surefire 结果提取的测试套件与逐项结果，含 MySQL 并发和回滚测试 |
| [业务流程记录](../business-flow-record.md) | 对照主流程、异常分支和统计结果 |

两个 HTTP 测试使用不同的独立测试库，讲座编号和报名编号不能跨报告混用。测试结果不保留请求体、响应正文、认证头或签名密钥。覆盖统计将每个请求方法和实际路径与 OpenAPI 的路径模板匹配，包含按设计返回拒绝状态的测试，不表示所有可能的输入组合均已覆盖。
