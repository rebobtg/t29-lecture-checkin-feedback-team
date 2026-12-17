# T29 讲座签到与反馈平台

软工 2401 第三组课程项目。系统支持学生、讲座主办方和平台管理员，覆盖讲座发布、报名、签到、开讲、反馈及统计。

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

模拟数据的演示账号和共享教学口令可在 `database/seed.sql` 的注释查阅。正式数据库请自行初始化账号。

## 验证

- 后端单元测试在 `backend` 目录运行 `mvn test`。
- MySQL 集成测试需使用单独的测试数据库。先导入同样的结构与模拟数据，设置 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD`、`JWT_SECRET` 和 `T29_INTEGRATION_TEST=true`，再运行 `mvn test`。测试会写入和清理测试数据。
- 前端在 `frontend` 目录运行 `npm test` 与 `npm run build`。

## 项目结构

- `backend/` 包含 Spring Boot、MyBatis-Plus、JWT 和 Knife4j 后端。
- `frontend/` 包含 Vue 3、Vue Router 和 Vite 前端。
- `database/` 包含 MySQL 建表脚本、教学模拟数据和核对脚本。
- `docs/asset-credits.md` 记录前端图片和字体来源。
- `scripts/` 包含后端启动脚本和基础 HTTP 冒烟测试。

本仓库使用黄静雯 v0.7 前后端作为集成基线，适配万津君反馈统计模块，并依据三人分工及课程报告补建报名签到模块。这里的提交记录从本次整理开始。
