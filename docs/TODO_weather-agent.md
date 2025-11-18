# Weather Agent 待办与缺失配置（TODO）

## 高优先级
- 增加单元测试：`AmapWeatherClient` 响应解析与错误处理
- 增加集成测试：`WeatherTool` 端到端查询与日志断言
- 引入轻量缓存：基于城市+时间窗口减少重复请求
- 失败重试：高德API调用三次退避策略与熔断保护

## 中优先级
- 扩展预报接口：支持 `extensions=all` 与未来24小时/7天
- 批量查询：支持多城市并发与限流
- 结果增强参数化：控制token与风格，支持个性化偏好

## 低优先级
- 完善文档：开发者指南与日志字段说明
- 统一日志格式：结构化JSON日志与trace-id
- 配置中心：将 `.env` 迁移至安全配置服务

## 缺失与配置项
- 环境变量：`DEEPSEEK_API_KEY`、`AMAP_API_KEY` 必填
- 端口配置：`--server.port=8081` 可覆盖
- 日志目录：`spring-ai-weather-agent/logs/weather-agent.log`

---
**更新时间**：2025-10-30  
**负责人**：SOLO Delivery Agent