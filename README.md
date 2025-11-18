# Spring AI Weather Agent

基于Spring AI Alibaba框架和DeepSeek模型的智能天气查询Agent，支持MCP协议和高德地图API。

## 项目概述

Weather Agent是一个智能天气查询应用程序，具有以下特性：

- 🤖 **智能对话**: 基于DeepSeek模型的自然语言交互
- 🌤️ **天气查询**: 集成高德地图天气API，支持实时天气和预报查询
- 🏙️ **智能匹配**: 支持中国大陆城市名称模糊匹配，精确到区县级别
- 🔧 **MCP协议**: 基于Model Context Protocol的工具调用
- 💻 **命令行界面**: 简洁友好的命令行交互体验

## 技术栈

- **Java**: 17
- **框架**: Spring Boot 3.2.0 + Spring AI Alibaba 1.0.0-M2
- **AI模型**: DeepSeek (通过DashScope)
- **天气API**: 高德地图天气API
- **构建工具**: Maven
- **测试框架**: JUnit 5 + Mockito

## 快速开始

### 1. 环境准备

确保您的系统已安装：
- JDK 17或更高版本
- Maven 3.6+

### 2. 配置API密钥

复制环境变量模板文件：
```bash
cp .env.template .env
```

编辑 `.env` 文件，填入您的API密钥：
```bash
# DashScope API Key (用于DeepSeek模型)
DASHSCOPE_API_KEY=your-dashscope-api-key-here

# 高德地图API Key (用于天气查询)
AMAP_API_KEY=your-amap-api-key-here
```

### 3. 准备城市数据

将城市数据文件复制到正确位置：
```bash
cp docs/AMap_adcode_citycode.xlsx src/main/resources/data/
```

### 4. 编译和运行

```bash
# 编译项目
mvn clean compile

# 运行应用程序
mvn spring-boot:run
```

或者：
```bash
# 打包
mvn clean package

# 运行JAR文件
java -jar target/spring-ai-weather-agent-1.0.0-SNAPSHOT.jar
```

## 使用说明

启动应用程序后，您可以通过命令行与Weather Agent进行对话：

```
欢迎使用Weather Agent！
请输入您想查询的城市天气，或输入 'exit' 退出。

> 北京天气怎么样？
正在查询北京的天气信息...

北京市当前天气：
- 温度：15°C
- 天气：晴
- 风向：北风
- 风力：3级
- 湿度：45%

> 上海明天天气预报
正在查询上海的天气预报...

上海市明天天气预报：
- 日期：2024-01-15
- 白天：多云，最高温度18°C
- 夜间：阴，最低温度12°C
- 风向：东南风，风力2-3级

> exit
感谢使用Weather Agent，再见！
```

## 项目结构

```
spring-ai-weather-agent/
├── docs/                           # 项目文档
│   ├── ALIGNMENT_weather-agent.md  # 需求对齐文档
│   ├── CONSENSUS_weather-agent.md  # 共识文档
│   ├── DESIGN_weather-agent.md     # 架构设计文档
│   ├── TASK_weather-agent.md       # 任务分解文档
│   ├── ACCEPTANCE_weather-agent.md # 验收文档
│   ├── amap_weather_api.md         # 高德天气API文档
│   └── AMap_adcode_citycode.xlsx   # 城市编码数据
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/alibaba/ai/weather/
│   │   │       ├── WeatherAgentApplication.java  # 应用程序入口
│   │   │       ├── config/                       # 配置类
│   │   │       ├── service/                      # 服务层
│   │   │       ├── mcp/                          # MCP协议实现
│   │   │       ├── agent/                        # Agent实现
│   │   │       ├── model/                        # 数据模型
│   │   │       └── cli/                          # 命令行界面
│   │   └── resources/
│   │       ├── application.yml                   # 应用配置
│   │       └── data/                             # 数据文件
│   └── test/                                     # 测试代码
├── pom.xml                                       # Maven配置
├── .env.template                                 # 环境变量模板
└── README.md                                     # 项目说明
```

## API密钥获取

### DashScope API Key
1. 访问 [DashScope控制台](https://dashscope.console.aliyun.com/)
2. 注册/登录阿里云账号
3. 创建API Key
4. 确保账户有足够的调用额度

### 高德地图API Key
1. 访问 [高德开放平台](https://console.amap.com/dev/key/app)
2. 注册/登录高德账号
3. 创建应用并获取API Key
4. 确保开启"Web服务API"权限

## 开发指南

### 添加新功能

1. 在相应的包下创建新的类
2. 遵循现有的代码结构和命名规范
3. 添加相应的单元测试
4. 更新文档

### 运行测试

```bash
# 运行所有测试
mvn test

# 运行特定测试类
mvn test -Dtest=WeatherServiceTest

# 生成测试报告
mvn jacoco:report
```

### 代码质量检查

```bash
# 编译检查
mvn compile

# 代码格式检查
mvn checkstyle:check
```

## 故障排除

### 常见问题

1. **编译失败**: 检查JDK版本是否为17+
2. **API调用失败**: 检查API密钥是否正确配置
3. **城市匹配失败**: 确保城市数据文件已正确放置
4. **网络连接问题**: 检查网络连接和防火墙设置

### 日志查看

应用程序日志保存在 `logs/weather-agent.log` 文件中，您可以通过查看日志来诊断问题：

```bash
tail -f logs/weather-agent.log
```

## 贡献指南

1. Fork本项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 创建Pull Request

## 许可证

本项目采用MIT许可证 - 查看 [LICENSE](LICENSE) 文件了解详情。

## 联系方式

如有问题或建议，请通过以下方式联系：

- 创建Issue: [GitHub Issues](https://github.com/your-repo/spring-ai-weather-agent/issues)
- 邮箱: your-email@example.com

## 更新日志

### v1.0.0 (2024-01-01)
- 初始版本发布
- 支持基础天气查询功能
- 集成DeepSeek模型和高德地图API
- 实现MCP协议支持
- 提供命令行交互界面
