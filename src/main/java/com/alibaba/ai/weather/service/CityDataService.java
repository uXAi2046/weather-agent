package com.alibaba.ai.weather.service;

import com.alibaba.ai.weather.config.WeatherProperties;
import com.alibaba.ai.weather.model.City;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * City Data Service
 * 
 * 城市数据管理服务，负责加载、缓存和查询城市数据
 * 
 * @author Spring AI Weather Agent
 * @version 1.0.0
 */
@Service
public class CityDataService {

    private static final Logger logger = LoggerFactory.getLogger(CityDataService.class);

    private final WeatherProperties weatherProperties;
    private final ResourceLoader resourceLoader;

    // 城市数据缓存
    private final Map<String, City> cityByAdcode = new ConcurrentHashMap<>();
    private final Map<String, List<City>> citiesByName = new ConcurrentHashMap<>();
    private final List<City> allCities = new ArrayList<>();

    public CityDataService(WeatherProperties weatherProperties, ResourceLoader resourceLoader) {
        this.weatherProperties = weatherProperties;
        this.resourceLoader = resourceLoader;
    }

    /**
     * 初始化城市数据
     */
    @PostConstruct
    public void initCityData() {
        try {
            loadCityDataFromExcel();
            buildIndexes();
            logger.info("城市数据加载完成，共加载 {} 个城市", allCities.size());
        } catch (Exception e) {
            logger.error("加载城市数据失败", e);
            throw new RuntimeException("Failed to load city data", e);
        }
    }

    /**
     * 从Excel文件加载城市数据
     */
    private void loadCityDataFromExcel() throws IOException {
        String dataFile = weatherProperties.getCity().getDataFile();
        logger.info("正在加载城市数据文件: {}", dataFile);
        Resource resource = resourceLoader.getResource(dataFile);
        
        if (!resource.exists()) {
            throw new RuntimeException("城市数据文件不存在: " + dataFile);
        }

        try (InputStream inputStream = resource.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream)) {
            
            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rowIterator = sheet.iterator();
            
            // 跳过标题行
            if (rowIterator.hasNext()) {
                rowIterator.next();
            }
            
            int rowCount = 0;
            int successCount = 0;
            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();
                rowCount++;
                City city = parseCityFromRow(row);
                if (city != null) {
                    allCities.add(city);
                    successCount++;
                    // 移除城市解析的详细DEBUG日志，只保留统计信息
                    // if (successCount <= 10) {
                    //     logger.debug("成功解析城市: {}", city);
                    // }
                }
            }
            logger.info("城市数据加载完成: 总行数={}, 成功解析={}", rowCount, successCount);
        }
    }

    /**
     * 从Excel行解析城市数据
     * Excel文件格式: 中文名, adcode, citycode
     */
    private City parseCityFromRow(Row row) {
        try {
            String cityName = getCellValueAsString(row.getCell(0));    // 第0列：中文名
            String adcode = getCellValueAsString(row.getCell(1));      // 第1列：adcode
            String provinceName = getCellValueAsString(row.getCell(2)); // 第2列：citycode (作为省份代码)
            String level = null;      // Excel中没有level字段
            String longitude = null;  // Excel中没有经度字段
            String latitude = null;   // Excel中没有纬度字段

            if (adcode == null || cityName == null) {
                return null;
            }

            return new City(adcode, cityName, provinceName, level, longitude, latitude);
        } catch (Exception e) {
            logger.warn("解析城市数据行失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 获取单元格值作为字符串
     */
    private String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return null;
        }
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return null;
        }
    }

    /**
     * 构建索引以提高查询性能
     */
    private void buildIndexes() {
        int aliasCount = 0;
        
        // 按城市编码建立索引
        for (City city : allCities) {
            cityByAdcode.put(city.getAdcode(), city);
            
            // 按城市名称建立索引
            String cityName = city.getCityName();
            citiesByName.computeIfAbsent(cityName, k -> new ArrayList<>()).add(city);
            
            // 为带"市"后缀的城市名称建立不带"市"的索引
            if (cityName.endsWith("市") && cityName.length() > 1) {
                String nameWithoutSuffix = cityName.substring(0, cityName.length() - 1);
                citiesByName.computeIfAbsent(nameWithoutSuffix, k -> new ArrayList<>()).add(city);
                aliasCount++;
            }
            
            // 如果省份名称不同于城市名称，也建立索引
            String provinceName = city.getProvinceName();
            if (provinceName != null && !provinceName.equals(cityName)) {
                citiesByName.computeIfAbsent(provinceName, k -> new ArrayList<>()).add(city);
            }
            
            // 建立完整名称索引
            String fullName = city.getFullName();
            if (!fullName.equals(cityName)) {
                citiesByName.computeIfAbsent(fullName, k -> new ArrayList<>()).add(city);
            }
        }
        
        logger.info("城市索引构建完成，adcode索引: {}, name索引: {}, 别名索引: {}", 
                   cityByAdcode.size(), citiesByName.size(), aliasCount);
    }

    /**
     * 根据城市编码查询城市
     * 
     * @param adcode 城市编码
     * @return 城市信息，如果不存在返回null
     */
    public City getCityByAdcode(String adcode) {
        return cityByAdcode.get(adcode);
    }

    /**
     * 根据城市名称获取城市列表
     * 
     * @param cityName 城市名称
     * @return 匹配的城市列表
     */
    public List<City> getCitiesByName(String cityName) {
        if (cityName == null || cityName.trim().isEmpty()) {
            return Collections.emptyList();
        }
        String trimmedName = cityName.trim();
        List<City> result = citiesByName.getOrDefault(trimmedName, Collections.emptyList());
        logger.debug("根据城市名称查找: '{}' -> 找到{}个城市", trimmedName, result.size());
        if (!result.isEmpty()) {
            logger.debug("找到的城市: {}", result);
        }
        return result;
    }

    /**
     * 获取所有城市数据
     * 
     * @return 所有城市列表
     */
    public List<City> getAllCities() {
        return new ArrayList<>(allCities);
    }

    /**
     * 根据关键词搜索城市
     * 
     * @param keyword 搜索关键词
     * @return 匹配的城市列表
     */
    public List<City> searchCities(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return Collections.emptyList();
        }
        
        keyword = keyword.trim();
        List<City> results = new ArrayList<>();
        
        // 精确匹配
        List<City> exactMatches = citiesByName.get(keyword);
        if (exactMatches != null) {
            results.addAll(exactMatches);
        }
        
        // 模糊匹配
        for (City city : allCities) {
            if (!results.contains(city)) {
                if (city.getCityName().contains(keyword) || 
                    (city.getProvinceName() != null && city.getProvinceName().contains(keyword)) ||
                    city.getFullName().contains(keyword)) {
                    results.add(city);
                }
            }
        }
        
        return results;
    }

    /**
     * 获取城市数据统计信息
     * 
     * @return 统计信息
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCities", allCities.size());
        stats.put("adcodeIndexSize", cityByAdcode.size());
        stats.put("nameIndexSize", citiesByName.size());
        
        // 按级别统计
        Map<String, Long> levelStats = new HashMap<>();
        for (City city : allCities) {
            String level = city.getLevel();
            levelStats.put(level, levelStats.getOrDefault(level, 0L) + 1);
        }
        stats.put("levelStatistics", levelStats);
        
        return stats;
    }
}