package com.alibaba.ai.weather.model;

import java.util.Objects;

/**
 * City Data Model
 * 
 * 城市数据模型，包含城市的基本信息和编码
 * 
 * @author Spring AI Weather Agent
 * @version 1.0.0
 */
public class City {
    
    /**
     * 城市编码（高德地图城市编码）
     */
    private String adcode;
    
    /**
     * 城市名称
     */
    private String cityName;
    
    /**
     * 省份名称
     */
    private String provinceName;
    
    /**
     * 城市级别（省、市、区县）
     */
    private String level;
    
    /**
     * 中心点经度
     */
    private String longitude;
    
    /**
     * 中心点纬度
     */
    private String latitude;

    // 构造函数
    public City() {}

    public City(String adcode, String cityName, String provinceName, String level) {
        this.adcode = adcode;
        this.cityName = cityName;
        this.provinceName = provinceName;
        this.level = level;
    }

    public City(String adcode, String cityName, String provinceName, String level, 
                String longitude, String latitude) {
        this.adcode = adcode;
        this.cityName = cityName;
        this.provinceName = provinceName;
        this.level = level;
        this.longitude = longitude;
        this.latitude = latitude;
    }

    // Getters and Setters
    public String getAdcode() {
        return adcode;
    }

    public void setAdcode(String adcode) {
        this.adcode = adcode;
    }

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }

    public String getProvinceName() {
        return provinceName;
    }

    public void setProvinceName(String provinceName) {
        this.provinceName = provinceName;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    /**
     * 获取完整的城市名称（省份+城市）
     * 
     * @return 完整城市名称
     */
    public String getFullName() {
        if (provinceName != null && !provinceName.equals(cityName)) {
            return provinceName + cityName;
        }
        return cityName;
    }

    /**
     * 检查是否为直辖市
     * 
     * @return 是否为直辖市
     */
    public boolean isMunicipality() {
        return "北京市".equals(cityName) || "上海市".equals(cityName) || 
               "天津市".equals(cityName) || "重庆市".equals(cityName);
    }

    /**
     * 检查是否为省级行政区
     * 
     * @return 是否为省级行政区
     */
    public boolean isProvince() {
        return "province".equals(level) || "直辖市".equals(level);
    }

    /**
     * 检查是否为市级行政区
     * 
     * @return 是否为市级行政区
     */
    public boolean isCity() {
        return "city".equals(level) || "地级市".equals(level);
    }

    /**
     * 检查是否为区县级行政区
     * 
     * @return 是否为区县级行政区
     */
    public boolean isDistrict() {
        return "district".equals(level) || "区县".equals(level);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        City city = (City) o;
        return Objects.equals(adcode, city.adcode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(adcode);
    }

    @Override
    public String toString() {
        return "City{" +
                "adcode='" + adcode + '\'' +
                ", cityName='" + cityName + '\'' +
                ", provinceName='" + provinceName + '\'' +
                ", level='" + level + '\'' +
                ", longitude='" + longitude + '\'' +
                ", latitude='" + latitude + '\'' +
                '}';
    }
}