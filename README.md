# 银行转账与对账管理系统

一个用于展示 Java 后端开发与软件测试能力的 Spring Boot 项目，覆盖账户管理、资金转账、交易流水和日终对账。

## 技术栈

- Java 17、Spring Boot 3、Spring Data JPA
- H2 内存数据库（默认快速启动）；可选 MySQL 8
- Redis（转账请求的 24 小时幂等控制）
- 原生 HTML / CSS / JavaScript 前端
- Swagger UI、Postman、JUnit 5、Mockito

## 已实现功能

1. 账户创建与余额查询。
2. 转账：事务与固定顺序悲观锁，保证扣款、入账和流水写入的一致性。
3. 幂等：通过 `Idempotency-Key` 与 Redis 拦截重复提交；Redis 不可用时不影响基础转账流程。
4. 日终对账：按日期汇总成功交易笔数和金额，并保存对账结果。
5. 可视化前端：首页可进行账户创建、转账、余额查询和日终对账。
6. Swagger 接口文档与健康检查。

## 快速启动

前置：JDK 17+、Maven 3.9+。如需使用 MySQL 和 Redis，请先安装 Docker。

```bash
docker compose up -d
mvn spring-boot:run
```

未启动 MySQL 时，应用默认使用 H2 内存数据库。Redis 不可用不会阻断转账事务，但无法验证跨请求的幂等拦截。

运行自动化测试：

```bash
mvn test
```

## 访问地址

- 业务前端：http://localhost:8080
- Swagger 文档：http://localhost:8080/swagger-ui.html
- 健康检查：http://localhost:8080/actuator/health

## 测试资产

项目按软件测试作品集方式整理了可复用材料：

| 资料 | 用途 |
| --- | --- |
| [测试计划](docs/测试计划.md) | 测试目标、范围、风险与准入/退出标准 |
| [测试用例](docs/测试用例.md) | 账户、转账、对账及异常场景的核心用例 |
| [缺陷报告模板](docs/缺陷报告模板.md) | 可用于缺陷提交和复测闭环 |
| [测试报告](docs/测试报告.md) | 已验证范围、自动化测试与遗留风险 |
| `postman/银行转账与对账管理系统.postman_collection.json` | 可导入 Postman 的接口测试集合 |

自动化测试位于 `src/test/java`，覆盖正常转账、余额不足和同账户转账三个核心场景。

## 项目结构

```text
src/main/java                  后端接口、业务服务、实体与配置
src/main/resources/static      前端页面
src/test/java                  转账核心链路单元测试
docs/                          测试计划、测试用例、缺陷模板、测试报告
postman/                       可导入的 Postman 接口测试集合
```

## 接口示例

```bash
# 创建账户
curl -X POST http://localhost:8080/api/accounts -H "Content-Type: application/json" -d '{"accountNo":"A100001","ownerName":"张三","initialBalance":1000}'
curl -X POST http://localhost:8080/api/accounts -H "Content-Type: application/json" -d '{"accountNo":"A100002","ownerName":"李四","initialBalance":0}'

# 转账
curl -X POST http://localhost:8080/api/transfers -H "Content-Type: application/json" -H "Idempotency-Key: demo-key-001" -d '{"fromAccountNo":"A100001","toAccountNo":"A100002","amount":100}'

# 日终对账
curl -X POST http://localhost:8080/api/reconciliations/2026-08-10
```

## 简历表述

独立完成银行转账与对账管理系统，基于 Spring Boot、MySQL 与 Redis 实现账户、转账、交易流水和日终对账；使用数据库事务与悲观锁保障余额一致性，通过 `Idempotency-Key` 控制重复提交；配套输出测试计划、核心测试用例、缺陷模板、Postman 接口集合及 JUnit 自动化测试。
