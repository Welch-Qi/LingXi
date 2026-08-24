package com.lingxi.marketdata.app;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lingxi.id.api.IdGenerator;
import com.lingxi.marketdata.domain.GmMarket;
import com.lingxi.marketdata.infra.mapper.GmMarketMapper;
import com.lingxi.starter.core.exception.BizException;
import com.lingxi.starter.core.result.ErrorCode;
import com.lingxi.starter.core.result.Result;
import com.lingxi.starter.core.security.UserContext;
import com.lingxi.starter.core.tenant.TenantContext;
import com.lingxi.starter.security.annotation.RequirePermission;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/marketdata")
public class MarketdataController {

    private final GmMarketMapper marketMapper;
    private final IdGenerator idGenerator;

    public MarketdataController(GmMarketMapper marketMapper, IdGenerator idGenerator) {
        this.marketMapper = marketMapper;
        this.idGenerator = idGenerator;
    }

    @GetMapping("/markets")
    @RequirePermission("gm:market:view")
    public Result<Map<String, Object>> markets(
            @RequestParam(defaultValue = "1") long pageNo,
            @RequestParam(defaultValue = "20") long pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String region) {
        Long tenantId = resolveTenantId();
        LambdaQueryWrapper<GmMarket> wrapper = new LambdaQueryWrapper<GmMarket>()
                .eq(GmMarket::getTenantId, tenantId)
                .orderByDesc(GmMarket::getId);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(GmMarket::getCountryCode, keyword)
                    .or().like(GmMarket::getNameI18n, keyword)
                    .or().like(GmMarket::getRegion, keyword));
        }
        if (StringUtils.hasText(region)) {
            wrapper.eq(GmMarket::getRegion, region);
        }
        Page<GmMarket> page = marketMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
        return Result.ok(pageResult(page));
    }

    @GetMapping("/markets/{id}")
    @RequirePermission("gm:market:view")
    public Result<GmMarket> market(@PathVariable Long id) {
        return Result.ok(requireMarket(resolveTenantId(), id));
    }

    @PostMapping("/markets")
    @RequirePermission("gm:market:manage")
    public Result<GmMarket> createMarket(@RequestBody GmMarket body) {
        Long tenantId = resolveTenantId();
        if (!StringUtils.hasText(body.getCountryCode())) {
            return Result.fail("BAD_REQUEST", "countryCode is required");
        }
        body.setId(idGenerator.nextId());
        body.setTenantId(tenantId);
        if (!StringUtils.hasText(body.getBizCode())) {
            body.setBizCode(idGenerator.nextBizCode("GM"));
        }
        if (!StringUtils.hasText(body.getStatus())) {
            body.setStatus("ACTIVE");
        }
        if (!StringUtils.hasText(body.getNameI18n())) {
            body.setNameI18n("{\"zh-CN\":\"" + body.getCountryCode() + "\"}");
        }
        marketMapper.insert(body);
        return Result.ok(body);
    }

    @PutMapping("/markets/{id}")
    @RequirePermission("gm:market:manage")
    public Result<GmMarket> updateMarket(@PathVariable Long id, @RequestBody GmMarket body) {
        Long tenantId = resolveTenantId();
        GmMarket existing = requireMarket(tenantId, id);
        if (StringUtils.hasText(body.getCountryCode())) {
            existing.setCountryCode(body.getCountryCode());
        }
        if (body.getNameI18n() != null) {
            existing.setNameI18n(body.getNameI18n());
        }
        if (StringUtils.hasText(body.getRegion())) {
            existing.setRegion(body.getRegion());
        }
        if (StringUtils.hasText(body.getCurrency())) {
            existing.setCurrency(body.getCurrency());
        }
        if (StringUtils.hasText(body.getLanguage())) {
            existing.setLanguage(body.getLanguage());
        }
        if (StringUtils.hasText(body.getMarketSize())) {
            existing.setMarketSize(body.getMarketSize());
        }
        if (StringUtils.hasText(body.getGrowthRate())) {
            existing.setGrowthRate(body.getGrowthRate());
        }
        if (StringUtils.hasText(body.getRiskLevel())) {
            existing.setRiskLevel(body.getRiskLevel());
        }
        if (StringUtils.hasText(body.getStatus())) {
            existing.setStatus(body.getStatus());
        }
        if (StringUtils.hasText(body.getNotes())) {
            existing.setNotes(body.getNotes());
        }
        marketMapper.updateById(existing);
        return Result.ok(existing);
    }

    @DeleteMapping("/markets/{id}")
    @RequirePermission("gm:market:manage")
    public Result<Map<String, Object>> deleteMarket(@PathVariable Long id) {
        requireMarket(resolveTenantId(), id);
        marketMapper.deleteById(id);
        return Result.ok(Map.of("deleted", true, "id", id));
    }

    private GmMarket requireMarket(Long tenantId, Long id) {
        GmMarket row = marketMapper.selectOne(new LambdaQueryWrapper<GmMarket>()
                .eq(GmMarket::getId, id).eq(GmMarket::getTenantId, tenantId));
        if (row == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "market not found");
        }
        return row;
    }

    private static Map<String, Object> pageResult(Page<?> page) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("list", page.getRecords());
        data.put("total", page.getTotal());
        data.put("pageNo", page.getCurrent());
        data.put("pageSize", page.getSize());
        return data;
    }

    private Long resolveTenantId() {
        Long tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            tenantId = UserContext.require().getTenantId();
        }
        return tenantId;
    }
}
