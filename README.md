# 租车系统 (Car Rental System)

一个基于Java Swing和PostgreSQL的租车管理系统，支持用户登录、车辆预订、员工管理等功能。

## 技术栈

- **Java 22** - 编程语言
- **Gradle** - 构建工具
- **Swing** - GUI框架
- **PostgreSQL** - 数据库（使用Supabase）
- **jbcrypt** - 密码加密

## 项目结构

```
project_rebuild/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── datenbank/     # 数据库访问层
│   │   │   ├── service/       # 业务逻辑层
│   │   │   ├── ui/            # 用户界面
│   │   │   ├── panel/         # 面板组件
│   │   │   ├── adapter/       # 适配器模式
│   │   │   ├── defaults/      # 数据模型
│   │   │   └── main/          # 主程序入口
│   │   └── resources/
│   │       └── config.properties  # 数据库配置（需要创建）
├── build.gradle
├── config.properties.example
└── README.md
```

## 环境要求

- JDK 22 或更高版本
- Gradle 8.0+
- PostgreSQL数据库（或Supabase）

## 配置步骤

### 1. 克隆项目

```bash
git clone <repository-url>
cd project_rebuild
```

### 2. 配置数据库

复制配置模板并填入实际数据库信息：

```bash
cp config.properties.example config.properties
```

编辑 `config.properties` 文件：

```properties
db.url=jdbc:postgresql://your-host:6543/postgres
db.user=your-username
db.password=your-password
```

**或者使用环境变量（推荐用于生产环境）：**

```bash
export DB_URL=jdbc:postgresql://your-host:6543/postgres
export DB_USER=your-username
export DB_PASSWORD=your-password
```

环境变量优先级高于配置文件。

### 3. 安装依赖

```bash
gradle build
```

## 运行项目

### 使用Gradle命令行

```bash
gradle run
```

### 创建可执行JAR

```bash
gradle jar
java -jar build/libs/project_rebuild-1.0.0.jar
```

## 功能特性

- **用户认证**：基于BCrypt的密码加密登录系统
- **双重界面**：
  - 客户界面（KundenUI）：浏览和预订车辆
  - 员工界面（MitarbeiterUI）：管理车辆和订单
- **车辆管理**：查看可用车辆、查看详情
- **预订系统**：创建和管理租车订单
- **价格计算**：自动计算租赁价格（包含附加服务）
- **会话管理**：安全的用户会话处理

## 开发说明

### 编译项目

```bash
gradle build
```

### 运行测试

```bash
gradle test
```

### 清理构建

```bash
gradle clean
```

### 代码规范

- 使用适配器模式处理数据库访问
- 服务层与数据访问层分离
- 遵循Java模块化项目规范

## 数据库配置说明

### Supabase配置

如果使用Supabase：
1. 在Supabase Dashboard获取连接信息
2. 将连接字符串填入配置文件
3. 确保PostgreSQL连接池已启用

### 本地PostgreSQL

如果使用本地PostgreSQL：
1. 确保PostgreSQL服务正在运行
2. 创建数据库（如果需要）
3. 配置正确的连接信息

## 安全说明

- ⚠️ **不要提交 `config.properties` 到版本控制系统**
- 使用 `.gitignore` 忽略配置文件
- 生产环境应使用环境变量配置敏感信息
- 密码使用BCrypt加密存储

## 故障排除

### 连接数据库失败

检查配置文件是否正确创建并填入正确的信息：
```bash
# 检查配置文件是否存在
ls -la src/main/resources/config.properties
```

### 找不到Java模块

确保使用Gradle运行而不是直接用IDE运行：
```bash
gradle run
```

## 贡献指南

1. Fork项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启Pull Request

## 许可证

本项目用于教育目的。

## 联系方式

如有问题，请创建Issue。
