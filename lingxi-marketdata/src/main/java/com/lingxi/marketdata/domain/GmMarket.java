package com.lingxi.marketdata.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.lingxi.starter.mybatis.domain.BaseEntity;
import com.lingxi.starter.mybatis.type.JsonbStringTypeHandler;

/**
 * 目标市场档案（全球市场中心核心实体）：国家/区域市场主数据。
 * 作为全球市场中心的"市场底座"，独立于业务运营市场域(lingxi_biz.mkt_*)的数据来源。
 */
@TableName(value = "gm_market", schema = "lingxi_marketdata")
public class GmMarket extends BaseEntity {

    private String bizCode;
    private String countryCode;
    /** JSONB 多语言国名 {"zh-CN":"...","en-US":"..."} */
    @TableField(typeHandler = JsonbStringTypeHandler.class)
    private String nameI18n;
    private String region;
    private String currency;
    private String language;
    private String marketSize;
    private String growthRate;
    private String riskLevel;
    private String status;
    private String notes;

    public String getBizCode() {
        return bizCode;
    }

    public void setBizCode(String bizCode) {
        this.bizCode = bizCode;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public String getNameI18n() {
        return nameI18n;
    }

    public void setNameI18n(String nameI18n) {
        this.nameI18n = nameI18n;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getMarketSize() {
        return marketSize;
    }

    public void setMarketSize(String marketSize) {
        this.marketSize = marketSize;
    }

    public String getGrowthRate() {
        return growthRate;
    }

    public void setGrowthRate(String growthRate) {
        this.growthRate = growthRate;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
