# 银行转账与对账管理系统

用于练习金融业务中转账一致性、请求幂等和日终对账的 Spring Boot 后端项目。

## 技术栈

- Java 17、Spring Boot 3、Spring Data JPA
- MySQL 8（默认可用 H2 内存数据库快速启动）
- Redis（转账请求 24 小时幂等控制）
- Docker Compose（本地 MySQL / Redis）

## 已实现功能

1. 账户创建与余额查询
2. 转账：悲观锁 + 数据库事务保证余额扣减与入账的原子性
3. 幂等：请求需携带 `Idempotency-Key`，Redis 防止重复提交
4. 日终对账：按日期汇总成功交易笔数与金额，并落库对账结果
5. 可视化前端：访问首页即可完成账户创建、转账、余额查询和日终对账
6. Swagger 文档与健康检查：便于接口调试和运行状态确认

## 快速启动

前置条件：JDK 17+、Maven 3.9+；如需使用 MySQL 与 Redis，请先安装 Docker。

```bash
docker compose up -d
mvn spring-boot:run
```

未启动 MySQL 时，应用会默认使用 H2 内存数据库；Redis 不可用不影响转账事务，但不具备跨请求的幂等拦截能力。

运行测试：

```bash
mvn test
```

## 访问地址

- 业务前端：http://localhost:8080
- Swagger 接口文档：http://localhost:8080/swagger-ui.html
- 健康检查：http://localhost:8080/actuator/health

## 项目结构

```text
src/main/java      后端接口、业务服务、实体与配置
src/main/resources/static  原生 HTML/CSS/JS 前端页面
src/test/java      转账核心链路测试
postman/           可导入的 Postman 测试集合
```

## 接口示例

```bash
# 创建账户
curl -X POST http://localhost:8080/api/accounts -H "Content-Type: application/json" -d '{"accountNo":"A100001","ownerName":"张三","initialBalance":1000}'
curl -X POST http://localhost:8080/api/accounts -H "Content-Type: application/json" -d '{"accountNo":"A100002","ownerName":"李四","initialBalance":0}'

# 转账
curl -X POST http://localhost:8080/api/transfers -H "Content-Type: application/json" -H "Idempotency-Key: 9b3d7d2f-demo-001" -d '{"fromAccountNo":"A100001","toAccountNo":"A100002","amount":100}'

# 日终对账
curl -X POST http://localhost:8080/api/reconciliations/2026-08-08
```

## 简历表述（完成本项目并能演示后使用）

独立完成银行转账与对账管理系统，基于 Spring Boot、MySQL 与 Redis 实现账户、转账、流水和日终对账功能；使用数据库事务与悲观锁保障余额扣减和入账的一致性，并通过 Redis `Idempotency-Key` 控制重复提交。
