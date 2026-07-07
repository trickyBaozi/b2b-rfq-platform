# B2B交易平台 - 询报价模块

## 环境要求

| 工具 | 版本 | 实际安装路径 |
|------|------|-------------|
| JDK | 21.0.11 (Temurin) | `C:\Program Files\Eclipse Adoptium\jdk-21.0.11.10-hotspot` |
| Maven | 3.9.16 | `C:\Program Files\Java\apache-maven-3.9.16` |
| MySQL | 8.0.46 | `C:\mysql`（root/root） |
| Node.js | 18.20.8 | `C:\Program Files\nodejs` |

## 快速启动

### 1. 启动 MySQL

```powershell
# 管理员 PowerShell
net start MySQL
```

### 2. 创建数据库（仅首次）

```powershell
"C:\mysql\bin\mysql.exe" -u root -proot < doc\sql\schema.sql
```

### 3. 启动后端

应用首次启动会通过 `DataInitializer` 自动创建测试数据（密码使用 BCrypt 正确加密）。

```bash
cd trading-admin
mvn clean package -DskipTests
java -jar target/trading-platform-1.0.0.jar
```

后端启动后访问:
- API: http://localhost:8080
- Swagger 文档: http://127.0.0.1:8080/swagger-ui.html

### 4. 启动前端

```bash
cd trading-front
npm install
npm run dev
```

前端启动后访问: http://localhost:5173

## 测试账号

| 角色 | 用户名 | 密码 | 公司 |
|------|--------|------|------|
| 需求方 | buyer001 | 123456 | 杭州未来贸易有限公司 |
| 需求方 | buyer002 | 123456 | 江苏长江供应链有限公司 |
| 供应方 | seller001 | 123456 | 上海鑫达金属材料有限公司 |
| 供应方 | seller002 | 123456 | 宁波东海集团有限公司 |
| 供应方 | seller003 | 123456 | 广东珠江实业有限公司 |

## 业务流程

### 询价报价流程（需求方视角）

1. 用 buyer001 登录
2. 进入"创建询价"，填写信息，选择供应商，保存为草稿
3. 在"我的询价"中找到草稿，点击"发送"
4. 等待供应商报价
5. 点击询价详情，查看收到的报价
6. 选择合适的报价，点击"接受"（确认后其他报价自动拒绝）

### 报价流程（供应方视角）

1. 用 seller001 登录
2. 进入"收到的询价"，查看发给自己的询价
3. 点击"报价"，填写价格等信息
4. 在"我的报价"中发送草稿状态的报价
5. 等待需求方反馈

### 主动报价流程（供应方视角）

1. 用 seller001 登录
2. 进入"主动报价"
3. 选择目标需求方、商品，填写价格
4. 发送报价
5. 等待需求方接受或拒绝

## 项目结构

```
trading-platform/
├── trading-admin/          # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/java/com/trading/
│       ├── config/         # 配置类
│       ├── controller/     # 接口控制器
│       ├── service/        # 业务逻辑
│       ├── mapper/         # MyBatis Mapper
│       ├── entity/         # 数据库实体
│       ├── dto/            # 请求DTO
│       ├── vo/             # 响应VO
│       ├── enums/          # 枚举类
│       ├── security/       # JWT安全
│       ├── exception/      # 异常处理
│       └── util/           # 工具类
├── trading-front/          # Vue3 前端
│   └── src/
│       ├── api/            # API封装
│       ├── views/rfq/      # 询报价页面
│       ├── components/rfq/ # 询报价组件
│       ├── router/         # 路由
│       ├── stores/         # 状态管理
│       └── types/          # TypeScript类型
└── doc/sql/                # 数据库脚本
```

## 配置说明

- 后端配置: `trading-admin/src/main/resources/application-dev.yml`
- 数据库连接: `spring.datasource.url`、`username`、`password`
- JWT密钥: `jwt.secret`（生产环境请更换）
- 文件上传路径: `file.upload.path`（默认 ./uploads）
