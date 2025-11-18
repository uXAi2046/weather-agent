package com.alibaba.ai.weather.mcp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.List;
import java.util.ArrayList;

/**
 * 城市搜索MCP工具
 * 实现城市信息搜索功能
 */
public class CitySearchTool implements MCPTool {

    private static final Logger logger = LoggerFactory.getLogger(CitySearchTool.class);

    // 模拟城市数据库
    private static final List<CityInfo> CITIES = List.of(
        new CityInfo("北京", "北京市", "110000", "华北"),
        new CityInfo("上海", "上海市", "310000", "华东"),
        new CityInfo("广州", "广东省", "440100", "华南"),
        new CityInfo("深圳", "广东省", "440300", "华南"),
        new CityInfo("杭州", "浙江省", "330100", "华东"),
        new CityInfo("南京", "江苏省", "320100", "华东"),
        new CityInfo("武汉", "湖北省", "420100", "华中"),
        new CityInfo("成都", "四川省", "510100", "西南"),
        new CityInfo("西安", "陕西省", "610100", "西北"),
        new CityInfo("重庆", "重庆市", "500000", "西南"),
        new CityInfo("天津", "天津市", "120000", "华北"),
        new CityInfo("青岛", "山东省", "370200", "华东"),
        new CityInfo("大连", "辽宁省", "210200", "东北"),
        new CityInfo("厦门", "福建省", "350200", "华东"),
        new CityInfo("苏州", "江苏省", "320500", "华东")
    );

    @Override
    public String getName() {
        return "city_search";
    }

    @Override
    public String getDescription() {
        return "搜索城市信息，支持模糊匹配城市名称";
    }

    @Override
    public Map<String, Object> getSchema() {
        return Map.of(
            "type", "object",
            "properties", Map.of(
                "query", Map.of(
                    "type", "string",
                    "description", "要搜索的城市名称或关键词"
                )
            ),
            "required", new String[]{"query"}
        );
    }

    @Override
    public String execute(Map<String, Object> parameters) {
        logger.info("🏙️ [城市搜索工具] 开始执行城市搜索...");
        logger.info("📋 [工具参数] {}", parameters);

        try {
            String query = (String) parameters.get("query");
            if (query == null || query.trim().isEmpty()) {
                logger.error("❌ [参数错误] 搜索关键词不能为空");
                return "搜索关键词不能为空";
            }

            logger.info("🔍 [搜索关键词] {}", query);
            
            // 执行城市搜索
            logger.info("🌐 [数据库查询] 正在搜索城市数据库...");
            List<CityInfo> matchedCities = searchCities(query);
            logger.info("📊 [搜索结果] 找到 {} 个匹配的城市", matchedCities.size());

            String result = formatSearchResult(query, matchedCities);
            logger.info("✅ [工具执行完成] 城市搜索成功");
            
            return result;

        } catch (Exception e) {
            logger.error("❌ [工具执行失败] 城市搜索出现异常", e);
            return "城市搜索失败: " + e.getMessage();
        }
    }

    /**
     * 搜索城市
     */
    private List<CityInfo> searchCities(String query) {
        logger.info("🔎 [搜索算法] 使用模糊匹配算法搜索城市");
        
        List<CityInfo> results = new ArrayList<>();
        String lowerQuery = query.toLowerCase();
        
        for (CityInfo city : CITIES) {
            if (city.name.toLowerCase().contains(lowerQuery) || 
                city.province.toLowerCase().contains(lowerQuery) ||
                city.region.toLowerCase().contains(lowerQuery)) {
                results.add(city);
                logger.info("✅ [匹配成功] 城市: {}, 省份: {}, 区域: {}", 
                    city.name, city.province, city.region);
            }
        }
        
        logger.info("📈 [搜索统计] 总共匹配到 {} 个城市", results.size());
        return results;
    }

    /**
     * 格式化搜索结果
     */
    private String formatSearchResult(String query, List<CityInfo> cities) {
        if (cities.isEmpty()) {
            return String.format("未找到与 '%s' 相关的城市信息", query);
        }

        if (cities.size() == 1) {
            CityInfo city = cities.get(0);
            return String.format(
                "找到城市：%s\n" +
                "🏛️ 省份：%s\n" +
                "🏷️ 城市代码：%s\n" +
                "🗺️ 所属区域：%s",
                city.name, city.province, city.code, city.region
            );
        }

        StringBuilder result = new StringBuilder();
        result.append(String.format("找到 %d 个相关城市：\n", cities.size()));
        
        for (int i = 0; i < cities.size() && i < 10; i++) { // 最多显示10个
            CityInfo city = cities.get(i);
            result.append(String.format(
                "%d. %s (%s, %s)\n",
                i + 1, city.name, city.province, city.region
            ));
        }
        
        if (cities.size() > 10) {
            result.append(String.format("... 还有 %d 个城市", cities.size() - 10));
        }
        
        return result.toString();
    }

    /**
     * 城市信息数据结构
     */
    private static class CityInfo {
        final String name;
        final String province;
        final String code;
        final String region;

        CityInfo(String name, String province, String code, String region) {
            this.name = name;
            this.province = province;
            this.code = code;
            this.region = region;
        }
    }
}