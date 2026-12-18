# 知会 · 后端业务流程验证记录

2026 年 12 月 17 日在本机使用 Java 21、MySQL 8.0.45 和独立教学库执行。以下编号仅用于定位本次结果，重新运行时由接口返回新编号。

| 验证方式 | 实测结果 | 证据 |
|---|---|---|
| Maven 构建 | 88 项通过，其中 40 项 MySQL 集成测试，失败、错误、跳过均为 0 | [Surefire 摘要](api-test/maven-report.json) |
| Newman 6.2.1 | 71 个请求，182 项断言全部通过。覆盖 40 个方法与路径组合 | [逐项结果](api-test/newman-report.json) |
| Python HTTP 回归 | 90 项全部通过，含 55 次成功及 35 次符合预期的拒绝 | [状态码与业务码](api-test/http-report.json) |

## 从报名到统计

Newman 在独立的教学库创建讲座 13，容量 2。学生甲的报名编号为 16，学生乙为 17。下表编号对应集合中请求名称的前缀。

| 请求 | 业务场景 | 实际结果 |
|---|---|---|
| 01–17 | 登录、注册、改密、权限维护 | 匿名查询返回 401，学生访问用户列表返回 403，改密后旧令牌返回 401 |
| 18–32 | 场地、草稿、发布、查询 | 小数容量返回 400。学生查草稿、向草稿报名和签到均返回 404。跳过发布直接开讲返回 409。正常发布后可分页查到 |
| 33–45 | 报名、取消、重报、抢位 | 甲重新报名仍为 16。乙访问或取消甲的报名均返回 403。乙报名后丙因满员返回 409。另一主办方查名单返回 403 |
| 46–53 | 开放签到、开讲、核对名单 | 甲签到后通过另一入口重复签到返回 409。开讲后甲为 ATTENDED、乙为 NO_SHOW，签到和缺席名单各有 1 人 |
| 54–65 | 反馈和回复 | 乙缺席无法反馈，返回 403。甲提交五星反馈，重复提交返回 409。越权回复返回 403，所属主办方回复后甲可查到 |
| 66–71 | 统计和关闭 | 应到 2 人，签到 1 人，反馈 1 条。到场率 50%，反馈率 100%，平均分 5.0。按时关闭，最终状态 CLOSED |

数据库复查得到 13 条状态日志。其中讲座有草稿、开放报名、开放签到、开讲、开放反馈、关闭共 6 条。甲有报名、取消、重报、签到、到场共 5 条。乙有报名和缺席共 2 条。

## 异常分支、并发与回滚

Python 回归在另一独立库创建了讲座 51 和 52。51 号讲座验证旧版本重复发布、提前签到、场地缩容被拒绝，随后取消。学生访问已取消的场次返回 404。52 号讲座走完正常流程。

以下用例在 [MySqlIntegrationTest.java](../backend/src/test/java/com/t29/MySqlIntegrationTest.java) 中直接检查接口结果和数据库状态。

| 用例 | 通过的断言 |
|---|---|
| `twoStudentsCompetingForLastSeatCannotExceedCapacity` | 两名学生并发争抢最后一席，一个 200、一个 409，仅写入一条报名 |
| `simultaneousCheckinsViaBothEndpointsLeaveOneReceiptAndOneTrace` | 同一学生通过两个入口并发签到，只产生一次有效签到及对应处理记录和状态日志 |
| `startFixesCutoffRosterAndRollsBackEveryParticipantIfALogFails` | 模拟缺席日志写入失败后，讲座和报名恢复原状态，未留下部分结算日志。重试后可正常结算 |
| `bulkTransitionsPreserveEveryRecordWithoutPerStudentUpdates` | 11 条有效报名加 1 条已取消报名，开讲与取消分别验证。讲座和报名更新不超过三次，已取消记录保持不变 |
| `reRegistrationUsesLatestEffectiveDateButRetainsOriginalTrace` | 跨日重报归入最新一次有效报名日，首次报名时间仍在历史记录中 |
| `lastFractionOfCheckinWindowMustNotRoundIntoStartTime` | 开讲前最后一微秒的有效签到，存入数据库后仍早于开讲时间 |

异常模拟通过测试环境注入，未给正式接口增加调时或故障开关。
