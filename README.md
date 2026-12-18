# T29 讲座签到与反馈平台

软工 2401 第三组课程项目。系统支持学生、讲座主办方和平台管理员，覆盖讲座发布、报名、签到、开讲、反馈及统计。

## 后端验收入口

| 核对内容 | 文件 |
|---|---|
| 角色权限、讲座和参与状态图 | [业务需求](docs/requirements.md) |
| 9 张表、13 条外键和主要索引 | [数据库设计](docs/database-design.md) · [ER 图](docs/lecture-er.png) |
| 39 个接口方法，含取消报名的兼容路径共 40 个方法与路径组合 | [OpenAPI 导出](docs/api-doc/t29.openapi.json) |
| 登录、报名签到、反馈、统计、异常及越权 | [Postman 集合](docs/api-test/T29.postman_collection.json) · [运行说明](docs/api-test/README.md) |
| 测试结果、并发与事务回滚 | [业务流程记录](docs/business-flow-record.md) |

| 角色 | 可以完成的操作 |
| --- | --- |
| 学生 | 浏览讲座，报名、取消与重新报名，签到，查询参与记录，提交并查看反馈 |
| 讲座主办方 | 发起讲座，维护状态，查询本人讲座的报名、签到及缺席名单，回复反馈，查看统计 |
| 平台管理员 | 管理用户与场地，查看全平台讲座数据、汇总和趋势 |

## 小组分工

### 唐宇杰 · 报名签到与参与记录

- **报名与名额控制**。负责报名、取消和重新报名，以及报名列表、详情和主办方名单。使用讲座行锁和数据库唯一约束防止超员及重复报名，在同一事务内更新报名、处理记录和状态日志。
- **签到与缺席处理**。负责签到及其时间窗口校验、签到和缺席名单、参与记录查询，以及开讲时确认到场和标记缺席。负责 `lecture_registration`、`lecture_checkin` 和 `participation_process_record` 三张表。
- **前端交互**。负责讲座详情中的学生报名签到入口、「我的活动」、报名详情与处理记录，以及主办方报名、签到和缺席名单页面。
- **联调测试与答辩**。负责验证满员和并发报名、签到边界、越权拒绝与事务回滚，汇总接口测试和业务流程记录，并负责报告和答辩中的报名签到、并发控制与异常处理部分。

## 本地运行

需要 Java 21、Maven 3.9 或更新版本、MySQL 8.0、Node.js 22 或更新版本，以及 npm。

1. 用 MySQL 客户端创建空库 `t29_demo`，选中它后依次执行 `database/schema.sql` 和 `database/seed.sql`。两个脚本分别建立表结构和导入教学模拟数据。
2. 在项目根目录复制 `.env.example` 为 `.env`，填写自己的数据库账号与密码，并设置独立的 JWT 密钥。密钥至少 32 字节。PowerShell 可以用 `[Guid]::NewGuid().ToString('N') + [Guid]::NewGuid().ToString('N')` 生成本地开发值。
3. 在 `backend` 目录运行 `mvn package`，回到项目根目录运行 `./scripts/start-backend.ps1`。默认健康接口是 `http://localhost:8080/api/health`。
4. 另开终端，在 `frontend` 目录运行 `npm ci` 和 `npm run dev`，然后访问 `http://localhost:5173`。

Linux 和 macOS 可将同样的环境变量导出到终端，然后运行 `java -jar backend/target/t29-backend.jar`。开发模式下，可在 `http://localhost:8080/doc.html` 查看当前版本的 Knife4j 文档。

Windows 启动脚本优先使用 `JAVA_HOME` 下的 Java，其次查找 PATH。进程环境变量优先于项目根目录的 `.env`，脚本退出时会清除临时加载的变量。数据库连接通过 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD` 指定。请分别设置各环境的 `JWT_SECRET`，令牌有效期 `TOKEN_MINUTES` 默认为 120。默认环境为 `dev`，设置 `SPRING_PROFILES_ACTIVE=prod` 后关闭接口文档，保留健康检查。业务时间按北京时间计算。

模拟账号见 `database/seed.sql` 的用户插入语句，共享教学口令见脚本注释。正式数据库请自行初始化账号。讲座时间按北京时间提交，精确到秒，例如 `2030-09-01T14:00:00`。

刚导入后，`student_01` 可以在 1 号讲座报名、在 5 号讲座签到、在 9 号讲座提交反馈。5 号讲座的签到窗口在导入后一小时结束。主办方 `organizer_demo` 可核对 9 号讲座的签到与缺席名单，两人应到、一人到场。只在空库执行建表与导入，已有数据库无需重新建表。可用 `database/verify.sql` 只读核对数据。

## 验证

- 后端单元测试在 `backend` 目录运行 `mvn test`。
- MySQL 集成测试需使用单独的测试数据库。先导入同样的结构与模拟数据，设置 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD`、`JWT_SECRET` 和 `T29_INTEGRATION_TEST=true`，再运行 `mvn test`。测试会写入和清理测试数据。
- 前端在 `frontend` 目录运行 `npm test` 与 `npm run build`。
- 真实 HTTP 验证需在独立教学库上启动后端。使用 Python 3 在项目根目录执行下列命令，按实际时钟在约一分钟内完成各阶段，覆盖权限、重复提交、满员、到场率和反馈回复。执行后保留新增的模拟账号、场地、讲座和操作历史。省略 `--full-flow` 可只跑基础检查。

```sh
python scripts/smoke_test.py --base http://127.0.0.1:8080 --full-flow --output .runtime/http-report.json
```

## 项目结构

- `backend/` 包含 Spring Boot、MyBatis-Plus、JWT 和 Knife4j 后端。
- `frontend/` 包含 Vue 3、Vue Router 和 Vite 前端。
- `database/` 包含 MySQL 建表脚本、教学模拟数据和核对脚本。
- `docs/asset-credits.md` 记录前端图片和字体来源。
- `scripts/` 包含后端启动脚本和基础 HTTP 冒烟测试。

本仓库使用黄静雯 v0.7 前后端作为集成基线，适配万津君反馈统计模块，并依据三人分工及课程报告补建报名签到模块。这里的提交记录从本次整理开始。
