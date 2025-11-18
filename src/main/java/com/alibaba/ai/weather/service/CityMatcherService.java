package com.alibaba.ai.weather.service;

import com.alibaba.ai.weather.model.City;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * City Matcher Service
 * 
 * 城市名称模糊匹配服务，支持精确匹配、拼音匹配、包含匹配等多种匹配策略
 * 
 * @author Spring AI Weather Agent
 * @version 1.0.0
 */
@Service
public class CityMatcherService {

    private static final Logger logger = LoggerFactory.getLogger(CityMatcherService.class);

    private final CityDataService cityDataService;

    // 常见城市别名映射
    private static final Map<String, String> CITY_ALIASES = new HashMap<>();
    
    static {
        // 直辖市别名
        CITY_ALIASES.put("北京", "北京市");
        CITY_ALIASES.put("上海", "上海市");
        CITY_ALIASES.put("天津", "天津市");
        CITY_ALIASES.put("重庆", "重庆市");
        
        // 常见别名
        CITY_ALIASES.put("广州", "广州市");
        CITY_ALIASES.put("深圳", "深圳市");
        CITY_ALIASES.put("杭州", "杭州市");
        CITY_ALIASES.put("南京", "南京市");
        CITY_ALIASES.put("苏州", "苏州市");
        CITY_ALIASES.put("成都", "成都市");
        CITY_ALIASES.put("武汉", "武汉市");
        CITY_ALIASES.put("西安", "西安市");
        CITY_ALIASES.put("长沙", "长沙市");
        CITY_ALIASES.put("郑州", "郑州市");
        CITY_ALIASES.put("济南", "济南市");
        CITY_ALIASES.put("青岛", "青岛市");
        CITY_ALIASES.put("大连", "大连市");
        CITY_ALIASES.put("沈阳", "沈阳市");
        CITY_ALIASES.put("哈尔滨", "哈尔滨市");
        CITY_ALIASES.put("长春", "长春市");
        CITY_ALIASES.put("石家庄", "石家庄市");
        CITY_ALIASES.put("太原", "太原市");
        CITY_ALIASES.put("呼和浩特", "呼和浩特市");
        CITY_ALIASES.put("银川", "银川市");
        CITY_ALIASES.put("西宁", "西宁市");
        CITY_ALIASES.put("兰州", "兰州市");
        CITY_ALIASES.put("乌鲁木齐", "乌鲁木齐市");
        CITY_ALIASES.put("拉萨", "拉萨市");
        CITY_ALIASES.put("昆明", "昆明市");
        CITY_ALIASES.put("贵阳", "贵阳市");
        CITY_ALIASES.put("南宁", "南宁市");
        CITY_ALIASES.put("海口", "海口市");
        CITY_ALIASES.put("三亚", "三亚市");
        CITY_ALIASES.put("福州", "福州市");
        CITY_ALIASES.put("厦门", "厦门市");
        CITY_ALIASES.put("南昌", "南昌市");
        CITY_ALIASES.put("合肥", "合肥市");
    }

    public CityMatcherService(CityDataService cityDataService) {
        this.cityDataService = cityDataService;
    }

    /**
     * 匹配城市
     * 
     * @param input 用户输入的城市名称
     * @return 匹配结果列表，按匹配度排序
     */
    public List<CityMatchResult> matchCities(String input) {
        if (input == null || input.trim().isEmpty()) {
            return Collections.emptyList();
        }

        String normalizedInput = normalizeInput(input.trim());
        logger.debug("匹配城市: 原始输入='{}', 标准化输入='{}'", input, normalizedInput);

        List<CityMatchResult> results = new ArrayList<>();

        // 1. 精确匹配
        addExactMatches(normalizedInput, results);

        // 2. 别名匹配
        addAliasMatches(normalizedInput, results);

        // 3. 包含匹配
        addContainsMatches(normalizedInput, results);

        // 4. 前缀匹配
        addPrefixMatches(normalizedInput, results);

        // 5. 后缀匹配
        addSuffixMatches(normalizedInput, results);

        // 去重并排序
        return results.stream()
                .distinct()
                .sorted((a, b) -> {
                    // 按匹配类型优先级排序
                    int typeCompare = Integer.compare(a.getMatchType().getPriority(), b.getMatchType().getPriority());
                    if (typeCompare != 0) {
                        return typeCompare;
                    }
                    // 按匹配分数排序
                    return Double.compare(b.getScore(), a.getScore());
                })
                .limit(10) // 限制返回结果数量
                .collect(Collectors.toList());
    }

    /**
     * 获取最佳匹配结果
     * 
     * @param input 用户输入的城市名称
     * @return 最佳匹配结果，如果没有匹配返回null
     */
    public CityMatchResult getBestMatch(String input) {
        List<CityMatchResult> matches = matchCities(input);
        return matches.isEmpty() ? null : matches.get(0);
    }

    /**
     * 标准化输入
     */
    private String normalizeInput(String input) {
        // 移除常见后缀
        String normalized = input;
        if (normalized.endsWith("市")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        if (normalized.endsWith("区")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        if (normalized.endsWith("县")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        if (normalized.endsWith("省")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }

    /**
     * 精确匹配
     */
    private void addExactMatches(String input, List<CityMatchResult> results) {
        logger.debug("精确匹配: 查找城市名称='{}'", input);
        List<City> exactMatches = cityDataService.getCitiesByName(input);
        logger.debug("精确匹配结果: 找到{}个城市", exactMatches.size());
        for (City city : exactMatches) {
            logger.debug("精确匹配成功: {}", city);
            results.add(new CityMatchResult(city, MatchType.EXACT, 1.0));
        }

        // 尝试添加"市"后缀的精确匹配
        if (!input.endsWith("市")) {
            String cityWithSuffix = input + "市";
            logger.debug("精确匹配: 查找城市名称='{}'", cityWithSuffix);
            List<City> cityMatches = cityDataService.getCitiesByName(cityWithSuffix);
            logger.debug("精确匹配结果(带市后缀): 找到{}个城市", cityMatches.size());
            for (City city : cityMatches) {
                logger.debug("精确匹配成功(带市后缀): {}", city);
                results.add(new CityMatchResult(city, MatchType.EXACT, 1.0));
            }
        }
    }

    /**
     * 别名匹配
     */
    private void addAliasMatches(String input, List<CityMatchResult> results) {
        String alias = CITY_ALIASES.get(input);
        logger.debug("别名匹配: 输入='{}', 别名='{}'", input, alias);
        if (alias != null) {
            List<City> aliasMatches = cityDataService.getCitiesByName(alias);
            logger.debug("别名匹配结果: 找到{}个城市", aliasMatches.size());
            for (City city : aliasMatches) {
                logger.debug("别名匹配成功: {}", city);
                results.add(new CityMatchResult(city, MatchType.ALIAS, 0.95));
            }
        }
    }

    /**
     * 包含匹配
     */
    private void addContainsMatches(String input, List<CityMatchResult> results) {
        List<City> allCities = cityDataService.getAllCities();
        for (City city : allCities) {
            if (isAlreadyMatched(city, results)) {
                continue;
            }

            double score = calculateContainsScore(input, city);
            if (score > 0.5) {
                results.add(new CityMatchResult(city, MatchType.CONTAINS, score));
            }
        }
    }

    /**
     * 前缀匹配
     */
    private void addPrefixMatches(String input, List<CityMatchResult> results) {
        List<City> allCities = cityDataService.getAllCities();
        for (City city : allCities) {
            if (isAlreadyMatched(city, results)) {
                continue;
            }

            double score = calculatePrefixScore(input, city);
            if (score > 0.3) {
                results.add(new CityMatchResult(city, MatchType.PREFIX, score));
            }
        }
    }

    /**
     * 后缀匹配
     */
    private void addSuffixMatches(String input, List<CityMatchResult> results) {
        List<City> allCities = cityDataService.getAllCities();
        for (City city : allCities) {
            if (isAlreadyMatched(city, results)) {
                continue;
            }

            double score = calculateSuffixScore(input, city);
            if (score > 0.3) {
                results.add(new CityMatchResult(city, MatchType.SUFFIX, score));
            }
        }
    }

    /**
     * 计算包含匹配分数
     */
    private double calculateContainsScore(String input, City city) {
        String cityName = city.getCityName();
        String provinceName = city.getProvinceName();
        String fullName = city.getFullName();

        if (cityName.contains(input) || input.contains(cityName)) {
            return 0.8;
        }
        if (provinceName != null && (provinceName.contains(input) || input.contains(provinceName))) {
            return 0.7;
        }
        if (fullName.contains(input) || input.contains(fullName)) {
            return 0.6;
        }
        return 0.0;
    }

    /**
     * 计算前缀匹配分数
     */
    private double calculatePrefixScore(String input, City city) {
        String cityName = city.getCityName();
        String provinceName = city.getProvinceName();

        if (cityName.startsWith(input) || input.startsWith(cityName)) {
            return 0.6;
        }
        if (provinceName != null && (provinceName.startsWith(input) || input.startsWith(provinceName))) {
            return 0.5;
        }
        return 0.0;
    }

    /**
     * 计算后缀匹配分数
     */
    private double calculateSuffixScore(String input, City city) {
        String cityName = city.getCityName();
        String provinceName = city.getProvinceName();

        if (cityName.endsWith(input) || input.endsWith(cityName)) {
            return 0.5;
        }
        if (provinceName != null && (provinceName.endsWith(input) || input.endsWith(provinceName))) {
            return 0.4;
        }
        return 0.0;
    }

    /**
     * 检查城市是否已经在结果中
     */
    private boolean isAlreadyMatched(City city, List<CityMatchResult> results) {
        return results.stream().anyMatch(result -> result.getCity().equals(city));
    }

    /**
     * 城市匹配结果
     */
    public static class CityMatchResult {
        private final City city;
        private final MatchType matchType;
        private final double score;

        public CityMatchResult(City city, MatchType matchType, double score) {
            this.city = city;
            this.matchType = matchType;
            this.score = score;
        }

        public City getCity() {
            return city;
        }

        public MatchType getMatchType() {
            return matchType;
        }

        public double getScore() {
            return score;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            CityMatchResult that = (CityMatchResult) o;
            return Objects.equals(city, that.city);
        }

        @Override
        public int hashCode() {
            return Objects.hash(city);
        }

        @Override
        public String toString() {
            return "CityMatchResult{" +
                    "city=" + city.getCityName() +
                    ", matchType=" + matchType +
                    ", score=" + score +
                    '}';
        }
    }

    /**
     * 匹配类型枚举
     */
    public enum MatchType {
        EXACT(1),      // 精确匹配
        ALIAS(2),      // 别名匹配
        CONTAINS(3),   // 包含匹配
        PREFIX(4),     // 前缀匹配
        SUFFIX(5);     // 后缀匹配

        private final int priority;

        MatchType(int priority) {
            this.priority = priority;
        }

        public int getPriority() {
            return priority;
        }
    }
}