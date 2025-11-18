package com.alibaba.ai.weather.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Weather Information Model
 * 
 * 天气信息数据模型，对应高德地图天气API返回的数据结构
 * 
 * @author Spring AI Weather Agent
 * @version 1.0.0
 */
public class WeatherInfo {

    @JsonProperty("status")
    private String status;

    @JsonProperty("count")
    private String count;

    @JsonProperty("info")
    private String info;

    @JsonProperty("infocode")
    private String infocode;

    @JsonProperty("lives")
    private List<LiveWeather> lives;

    @JsonProperty("forecasts")
    private List<ForecastWeather> forecasts;

    // 查询时间戳
    private LocalDateTime queryTime;

    // 查询的城市信息
    private City queryCity;

    public WeatherInfo() {
        this.queryTime = LocalDateTime.now();
    }

    // Getters and Setters
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCount() {
        return count;
    }

    public void setCount(String count) {
        this.count = count;
    }

    public String getInfo() {
        return info;
    }

    public void setInfo(String info) {
        this.info = info;
    }

    public String getInfocode() {
        return infocode;
    }

    public void setInfocode(String infocode) {
        this.infocode = infocode;
    }

    public List<LiveWeather> getLives() {
        return lives;
    }

    public void setLives(List<LiveWeather> lives) {
        this.lives = lives;
    }

    public List<ForecastWeather> getForecasts() {
        return forecasts;
    }

    public void setForecasts(List<ForecastWeather> forecasts) {
        this.forecasts = forecasts;
    }

    public LocalDateTime getQueryTime() {
        return queryTime;
    }

    public void setQueryTime(LocalDateTime queryTime) {
        this.queryTime = queryTime;
    }

    public City getQueryCity() {
        return queryCity;
    }

    public void setQueryCity(City queryCity) {
        this.queryCity = queryCity;
    }

    /**
     * 检查API响应是否成功
     */
    public boolean isSuccess() {
        return "1".equals(status) && "OK".equals(info);
    }

    /**
     * 获取实时天气信息
     */
    public LiveWeather getLiveWeather() {
        return lives != null && !lives.isEmpty() ? lives.get(0) : null;
    }

    /**
     * 获取天气预报信息
     */
    public ForecastWeather getForecastWeather() {
        return forecasts != null && !forecasts.isEmpty() ? forecasts.get(0) : null;
    }

    @Override
    public String toString() {
        return "WeatherInfo{" +
                "status='" + status + '\'' +
                ", count='" + count + '\'' +
                ", info='" + info + '\'' +
                ", infocode='" + infocode + '\'' +
                ", queryTime=" + queryTime +
                ", queryCity=" + (queryCity != null ? queryCity.getCityName() : null) +
                '}';
    }

    /**
     * Live Weather Data
     * 实时天气数据
     */
    public static class LiveWeather {
        @JsonProperty("province")
        private String province;

        @JsonProperty("city")
        private String city;

        @JsonProperty("adcode")
        private String adcode;

        @JsonProperty("weather")
        private String weather;

        @JsonProperty("temperature")
        private String temperature;

        @JsonProperty("winddirection")
        private String windDirection;

        @JsonProperty("windpower")
        private String windPower;

        @JsonProperty("humidity")
        private String humidity;

        @JsonProperty("reporttime")
        private String reportTime;

        @JsonProperty("temperature_float")
        private String temperatureFloat;

        @JsonProperty("humidity_float")
        private String humidityFloat;

        // Getters and Setters
        public String getProvince() {
            return province;
        }

        public void setProvince(String province) {
            this.province = province;
        }

        public String getCity() {
            return city;
        }

        public void setCity(String city) {
            this.city = city;
        }

        public String getAdcode() {
            return adcode;
        }

        public void setAdcode(String adcode) {
            this.adcode = adcode;
        }

        public String getWeather() {
            return weather;
        }

        public void setWeather(String weather) {
            this.weather = weather;
        }

        public String getTemperature() {
            return temperature;
        }

        public void setTemperature(String temperature) {
            this.temperature = temperature;
        }

        public String getWindDirection() {
            return windDirection;
        }

        public void setWindDirection(String windDirection) {
            this.windDirection = windDirection;
        }

        public String getWindPower() {
            return windPower;
        }

        public void setWindPower(String windPower) {
            this.windPower = windPower;
        }

        public String getHumidity() {
            return humidity;
        }

        public void setHumidity(String humidity) {
            this.humidity = humidity;
        }

        public String getReportTime() {
            return reportTime;
        }

        public void setReportTime(String reportTime) {
            this.reportTime = reportTime;
        }

        public String getTemperatureFloat() {
            return temperatureFloat;
        }

        public void setTemperatureFloat(String temperatureFloat) {
            this.temperatureFloat = temperatureFloat;
        }

        public String getHumidityFloat() {
            return humidityFloat;
        }

        public void setHumidityFloat(String humidityFloat) {
            this.humidityFloat = humidityFloat;
        }

        @Override
        public String toString() {
            return "LiveWeather{" +
                    "city='" + city + '\'' +
                    ", weather='" + weather + '\'' +
                    ", temperature='" + temperature + '\'' +
                    ", humidity='" + humidity + '\'' +
                    ", reportTime='" + reportTime + '\'' +
                    '}';
        }
    }

    /**
     * Forecast Weather Data
     * 天气预报数据
     */
    public static class ForecastWeather {
        @JsonProperty("city")
        private String city;

        @JsonProperty("adcode")
        private String adcode;

        @JsonProperty("province")
        private String province;

        @JsonProperty("reporttime")
        private String reportTime;

        @JsonProperty("casts")
        private List<DailyForecast> casts;

        // Getters and Setters
        public String getCity() {
            return city;
        }

        public void setCity(String city) {
            this.city = city;
        }

        public String getAdcode() {
            return adcode;
        }

        public void setAdcode(String adcode) {
            this.adcode = adcode;
        }

        public String getProvince() {
            return province;
        }

        public void setProvince(String province) {
            this.province = province;
        }

        public String getReportTime() {
            return reportTime;
        }

        public void setReportTime(String reportTime) {
            this.reportTime = reportTime;
        }

        public List<DailyForecast> getCasts() {
            return casts;
        }

        public void setCasts(List<DailyForecast> casts) {
            this.casts = casts;
        }

        @Override
        public String toString() {
            return "ForecastWeather{" +
                    "city='" + city + '\'' +
                    ", reportTime='" + reportTime + '\'' +
                    ", casts=" + (casts != null ? casts.size() : 0) + " days" +
                    '}';
        }
    }

    /**
     * Daily Forecast Data
     * 每日天气预报数据
     */
    public static class DailyForecast {
        @JsonProperty("date")
        private String date;

        @JsonProperty("week")
        private String week;

        @JsonProperty("dayweather")
        private String dayWeather;

        @JsonProperty("nightweather")
        private String nightWeather;

        @JsonProperty("daytemp")
        private String dayTemp;

        @JsonProperty("nighttemp")
        private String nightTemp;

        @JsonProperty("daywind")
        private String dayWind;

        @JsonProperty("nightwind")
        private String nightWind;

        @JsonProperty("daypower")
        private String dayPower;

        @JsonProperty("nightpower")
        private String nightPower;

        @JsonProperty("daytemp_float")
        private String dayTempFloat;

        @JsonProperty("nighttemp_float")
        private String nightTempFloat;

        // Getters and Setters
        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public String getWeek() {
            return week;
        }

        public void setWeek(String week) {
            this.week = week;
        }

        public String getDayWeather() {
            return dayWeather;
        }

        public void setDayWeather(String dayWeather) {
            this.dayWeather = dayWeather;
        }

        public String getNightWeather() {
            return nightWeather;
        }

        public void setNightWeather(String nightWeather) {
            this.nightWeather = nightWeather;
        }

        public String getDayTemp() {
            return dayTemp;
        }

        public void setDayTemp(String dayTemp) {
            this.dayTemp = dayTemp;
        }

        public String getNightTemp() {
            return nightTemp;
        }

        public void setNightTemp(String nightTemp) {
            this.nightTemp = nightTemp;
        }

        public String getDayWind() {
            return dayWind;
        }

        public void setDayWind(String dayWind) {
            this.dayWind = dayWind;
        }

        public String getNightWind() {
            return nightWind;
        }

        public void setNightWind(String nightWind) {
            this.nightWind = nightWind;
        }

        public String getDayPower() {
            return dayPower;
        }

        public void setDayPower(String dayPower) {
            this.dayPower = dayPower;
        }

        public String getNightPower() {
            return nightPower;
        }

        public void setNightPower(String nightPower) {
            this.nightPower = nightPower;
        }

        public String getDayTempFloat() {
            return dayTempFloat;
        }

        public void setDayTempFloat(String dayTempFloat) {
            this.dayTempFloat = dayTempFloat;
        }

        public String getNightTempFloat() {
            return nightTempFloat;
        }

        public void setNightTempFloat(String nightTempFloat) {
            this.nightTempFloat = nightTempFloat;
        }

        @Override
        public String toString() {
            return "DailyForecast{" +
                    "date='" + date + '\'' +
                    ", dayWeather='" + dayWeather + '\'' +
                    ", nightWeather='" + nightWeather + '\'' +
                    ", dayTemp='" + dayTemp + '\'' +
                    ", nightTemp='" + nightTemp + '\'' +
                    '}';
        }
    }
}