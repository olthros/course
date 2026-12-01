# 选课微服务：第 11 周

在第 08 周服务通信的基础上增加 API 网关、账号登录和 JWT 认证。
三个业务服务仍使用独立数据库，并注册到 Nacos 的 `COURSE_GROUP`。
业务入口为 `gateway-service` 的 8080 端口；业务服务和数据库不向宿主机发布端口。

## 启动

需要 Docker Compose、curl、jq 和 openssl。在本目录执行：

```bash
cp .env.example .env
openssl rand -base64 64 | tr -d '\n'; echo
openssl rand -base64 32
openssl rand -hex 16
```

编辑 `.env`：依次将上述输出填入 `JWT_SECRET`、`NACOS_AUTH_TOKEN`
和 `NACOS_AUTH_IDENTITY_VALUE`，并填写数据库密码、`NACOS_PASSWORD`、
`DEMO_STUDENT_PASSWORD`、`DEMO_ADMIN_PASSWORD` 和 `RABBITMQ_PASSWORD`。
同时设置 `NOTIFICATION_DB_PASSWORD`。不要提交 `.env`。

```bash
docker compose up -d nacos
```

首次启动时访问 <http://localhost:18080/> 初始化 Nacos 管理员，密码必须与
`NACOS_PASSWORD` 一致。随后执行：

```bash
docker compose up -d --build
docker compose ps
```

等待服务启动和注册后，在当前 shell 中设置上述两个演示账号密码，并执行：

```bash
export DEMO_STUDENT_PASSWORD='替换为学生密码'
export DEMO_ADMIN_PASSWORD='替换为管理员密码'
bash scripts/smoke-test.sh
```

首次启动用户服务时会创建 `student1` 和 `admin`，密码仅以 BCrypt 哈希保存。
学生账号关联学生编号为 `S001` 的记录。已有账号不会因环境变量变更而重设密码。
若与 Todo 同时运行，调整 `GATEWAY_PORT` 和 Nacos 的三个宿主机端口。

## 登录与访问

```bash
curl -i -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"student1","password":"替换为学生密码"}'
curl -i http://localhost:8080/api/students \
  -H 'Authorization: Bearer 替换为返回的 token'
```

未登录访问受保护接口返回 401；学生创建课程返回 403，管理员通过角色检查。
网关清除客户端的身份请求头，再写入经过签名验证的身份。课程名额的增减仍由
选课服务通过内部网络调用；这些调用及本地数据库事务的失败边界与第 08 周相同。

本示例展示网关认证，不是完整的生产安全方案：下游尚需资源级授权、服务身份验证
及网络策略，不能仅凭关闭宿主机端口信任内部网络。不要在截图中泄露令牌或密码。

## 配置中心

登录 Nacos 控制台，在默认命名空间、`DEFAULT_GROUP` 下分别创建 YAML 配置
`common-mysql.yaml` 和 `enrollment-service-dev.yaml`，内容见 `nacos-config/`。
第一个文件提供非敏感的连接池配置；第二个文件设置容量预警阈值。

选择一门有剩余容量的课程并选课，在 `docker compose logs enrollment-service`
中观察已选人数和当前阈值。修改并发布 `warning-threshold` 后再次选课，
日志应显示新的阈值，无需重建或重启服务。预警读取失败不会改变选课结果；
它不解决远程占用名额和本地保存之间的事务一致性问题。

导入使用 `optional:`，配置不可用时服务使用默认阈值 0.8。密码和 JWT 密钥
仍从环境变量读取，不放在 Nacos 示例文件中。

## 异步通知

选课事务提交后，选课服务发布 `EnrollmentCreated` 事件。通知服务从
`enrollment.notification.queue` 消费并将通知写入自己的数据库；事件 ID 是唯一键，
重复投递不会重复产生通知。失败消息在有限次数重试后进入 `dlx.queue`。

学生使用自己的 Token 查询 `GET /api/notifications/student/{studentId}`。
RabbitMQ 管理界面默认在 <http://localhost:15672/>，账号和密码来自 `.env`。
数据库提交与发送消息不是原子操作：提交后、发送前进程退出仍可能丢失通知，
不要将本章的直接发送视为可靠投递方案。

## 测试

```bash
bash scripts/test.sh
```

测试使用 H2 和模拟依赖，不需要运行 Nacos。依赖版本见
[课程技术栈](../../../docs/TECH_STACK.md)；完整的第 08 周步骤可查看 `2026-W08-service-communication`。
