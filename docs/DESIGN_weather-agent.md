# Weather Agent 架构设计文档

## 1. 整体架构设计

### 1.1 系统架构图

```mermaid
graph TD
    A[用户命令行输入] --> B[Weather Agent CLI]
    B --> C[ReactAgent Core]
    C --> D[DeepSeek Chat Model]
    C --> E[Weather MCP Server]
    E --> F[City Name Matcher]
    E --> G[AMap Weather API Client]
    G --> H[高德地图天气API]
    F --> I[City Code Database]
    
    subgraph "Agent Layer"
        B
        C
    end
    
    subgraph "AI Model Layer"
        D
    end
    
    subgraph "MCP Service Layer"
        E
        F
        G
    end
    
    subgraph "External Services"
        H
        I
    end
    
    style A fill:#e1f5fe
    style H fill:#fff3e0
    style I fill:#fff3e0
```

### 1.2 分层架构设计

```mermaid
graph TB
    subgraph "Presentation Layer"
        CLI[Command Line Interface]
    end
    
    subgraph "Agent Layer"
        RA[ReactAgent]
        AC[Agent Controller]
    end
    
    subgraph "Service Layer"
        MCP[Weather MCP Server]
        CNM[City Name Matcher]
        WS[Weather Service]
    end
    
    subgraph "Integration Layer"
        API[AMap API Client]
        CM[Configuration Manager]
    end
    
    subgraph "External Layer"
        AMAP[高德地图API]
        DS[DeepSeek Model]
    end
    
    CLI --> AC
    AC --> RA
    RA --> MCP
    MCP --> CNM
    MCP --> WS
    WS --> API
    API --> AMAP
    RA --> DS
    CNM --> CM
    API --> CM
```

## 2. 核心组件设计

### 2.1 ReactAgent 组件
- **职责**: 处理用户输入，理解查询意图，生成响应
- **输入**: 用户自然语言查询
- **输出**: 格式化的天气信息
- **依赖**: DeepSeek模型、Weather MCP Server

### 2.2 Weather MCP Server
- **职责**: 实现MCP协议，封装天气查询逻辑
- **功能**: 
  - 城市名称解析和匹配
  - 天气API调用
  - 数据格式转换
- **接口**: 符合MCP协议规范的标准接口

### 2.3 City Name Matcher
- **职责**: 智能城市名称匹配
- **算法**: 
  - 精确匹配优先
  - 拼音模糊匹配
  - 简称和别名支持
- **数据源**: 高德地图城市编码表

### 2.4 AMap Weather API Client
- **职责**: 封装高德地图API调用
- **功能**:
  - HTTP请求封装
  - 响应数据解析
  - 错误处理和重试

## 3. MCP协议集成方案

### 3.1 MCP Server 实现

```mermaid
sequenceDiagram
    participant Agent as ReactAgent
    participant MCP as Weather MCP Server
    participant Matcher as City Matcher
    participant API as AMap API Client
    participant AMap as 高德地图API
    
    Agent->>MCP: weather_query(city, type)
    MCP->>Matcher: matchCity(cityName)
    Matcher-->>MCP: cityCode
    MCP->>API: getWeather(cityCode, extensions)
    API->>AMap: HTTP GET /v3/weather/weatherInfo
    AMap-->>API: JSON Response
    API-->>MCP: WeatherData
    MCP-->>Agent: FormattedWeatherInfo
```

### 3.2 MCP 工具定义

```json
{
  "name": "weather_query",
  "description": "查询指定城市的天气信息",
  "parameters": {
    "type": "object",
    "properties": {
      "city": {
        "type": "string",
        "description": "城市名称，支持模糊匹配"
      },
      "type": {
        "type": "string",
        "enum": ["current", "forecast"],
        "description": "查询类型：current-实时天气，forecast-天气预报"
      }
    },
    "required": ["city"]
  }
}
```

## 4. 高德地图API集成

### 4.1 API调用封装

```mermaid
graph LR
    A[Weather Service] --> B[API Client]
    B --> C[Request Builder]
    B --> D[Response Parser]
    B --> E[Error Handler]
    
    C --> F[高德地图API]
    F --> D
    E --> G[Retry Logic]
    G --> C
```

### 4.2 数据映射策略

| 高德API字段 | 内部数据模型 | 说明 |
|------------|-------------|------|
| weather | condition | 天气状况 |
| temperature | temp | 温度 |
| humidity | humidity | 湿度 |
| winddirection | windDir | 风向 |
| windpower | windLevel | 风力等级 |
| reporttime | updateTime | 更新时间 |

## 5. 城市名称模糊匹配策略

### 5.1 匹配算法流程

```mermaid
flowchart TD
    A[用户输入城市名] --> B{精确匹配?}
    B -->|是| C[返回城市编码]
    B -->|否| D{拼音匹配?}
    D -->|是| E[返回匹配结果]
    D -->|否| F{包含匹配?}
    F -->|是| G[返回候选列表]
    F -->|否| H[返回匹配失败]
    
    G --> I{候选数量=1?}
    I -->|是| C
    I -->|否| J[提示用户选择]
```

### 5.2 匹配规则优先级

1. **精确匹配**: 完全匹配城市名称
2. **拼音匹配**: 支持全拼和简拼
3. **包含匹配**: 城市名包含输入关键词
4. **别名匹配**: 支持常用简称和别名

## 6. 接口契约定义

### 6.1 Weather MCP Server 接口

```java
public interface WeatherMcpServer {
    /**
     * 查询天气信息
     * @param request 天气查询请求
     * @return 天气信息响应
     */
    WeatherResponse queryWeather(WeatherRequest request);
    
    /**
     * 获取支持的城市列表
     * @param keyword 搜索关键词
     * @return 城市列表
     */
    List<City> searchCities(String keyword);
}
```

### 6.2 数据模型定义

```java
public class WeatherRequest {
    private String city;          // 城市名称
    private QueryType type;       // 查询类型
    private String language;      // 语言设置
}

public class WeatherResponse {
    private String cityName;      // 城市名称
    private String condition;     // 天气状况
    private Integer temperature;  // 温度
    private Integer humidity;     // 湿度
    private String windDirection; // 风向
    private String windLevel;     // 风力等级
    private LocalDateTime updateTime; // 更新时间
    private List<ForecastDay> forecast; // 预报信息
}
```

## 7. 数据流向图

```mermaid
flowchart LR
    A[用户输入] --> B[CLI解析]
    B --> C[Agent处理]
    C --> D[意图识别]
    D --> E[MCP调用]
    E --> F[城市匹配]
    F --> G[API请求]
    G --> H[数据解析]
    H --> I[格式化输出]
    I --> J[用户界面]
    
    subgraph "数据转换"
        K[自然语言] --> L[结构化请求]
        L --> M[API参数]
        M --> N[JSON响应]
        N --> O[业务对象]
        O --> P[用户友好格式]
    end
```

## 8. 异常处理策略

### 8.1 异常分类处理

```mermaid
graph TD
    A[异常发生] --> B{异常类型}
    
    B -->|网络异常| C[重试机制]
    B -->|API限流| D[延迟重试]
    B -->|城市未找到| E[提示用户]
    B -->|参数错误| F[参数验证]
    B -->|系统异常| G[错误日志]
    
    C --> H[最大重试3次]
    D --> I[指数退避策略]
    E --> J[模糊匹配建议]
    F --> K[友好错误提示]
    G --> L[降级处理]
```

### 8.2 错误处理机制

| 异常类型 | 处理策略 | 用户提示 |
|---------|---------|---------|
| 网络超时 | 自动重试3次 | "网络连接超时，正在重试..." |
| API限流 | 延迟重试 | "服务繁忙，请稍后再试" |
| 城市未找到 | 模糊匹配建议 | "未找到该城市，您是否要查询：..." |
| API Key无效 | 配置检查 | "配置错误，请检查API密钥" |
| 数据解析错误 | 降级处理 | "数据格式异常，返回基础信息" |

## 9. 性能优化设计

### 9.1 缓存策略
- **城市编码缓存**: 启动时加载，内存存储
- **天气数据缓存**: 5分钟有效期，避免频繁API调用
- **模型响应缓存**: 相同查询1分钟内复用结果

### 9.2 性能指标
- **响应时间**: < 5秒
- **API调用频率**: < 100次/小时
- **内存使用**: < 256MB
- **启动时间**: < 10秒

## 10. 安全设计

### 10.1 敏感信息管理
- API Key存储在.env文件中
- 配置文件不提交到版本控制
- 运行时动态加载配置

### 10.2 输入验证
- 城市名称长度限制
- 特殊字符过滤
- SQL注入防护（虽然不涉及数据库）

## 11. 部署架构

### 11.1 项目结构
```
spring-ai-weather-agent/
├── src/main/java/
│   ├── com/alibaba/weather/
│   │   ├── WeatherAgentApplication.java
│   │   ├── agent/
│   │   │   └── WeatherReactAgent.java
│   │   ├── mcp/
│   │   │   └── WeatherMcpServer.java
│   │   ├── service/
│   │   │   ├── WeatherService.java
│   │   │   └── CityMatcherService.java
│   │   └── client/
│   │       └── AmapWeatherClient.java
├── src/main/resources/
│   ├── application.yml
│   └── cities.json
├── .env.template
└── pom.xml
```

### 11.2 配置管理
- 使用Spring Boot配置体系
- 环境变量优先级最高
- 提供配置模板文件

这个架构设计确保了系统的可扩展性、可维护性和高性能，同时严格遵循了MCP协议规范和Spring AI Alibaba框架的最佳实践。