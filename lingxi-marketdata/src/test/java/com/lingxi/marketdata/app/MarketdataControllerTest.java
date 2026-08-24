package com.lingxi.marketdata.app;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lingxi.id.api.IdGenerator;
import com.lingxi.marketdata.domain.GmMarket;
import com.lingxi.marketdata.infra.mapper.GmMarketMapper;
import com.lingxi.starter.core.security.DataScope;
import com.lingxi.starter.core.security.UserContext;
import com.lingxi.starter.security.permission.PermissionDecisionClient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = MarketdataController.class)
@AutoConfigureMockMvc(addFilters = false)
class MarketdataControllerTest {

    private static final Long TENANT_ID = 10086L;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private GmMarketMapper marketMapper;

    @MockBean
    private IdGenerator idGenerator;

    @MockBean
    private PermissionDecisionClient permissionDecisionClient;

    @BeforeEach
    void setUp() {
        UserContext.set(new UserContext.UserPrincipal(
                "10086001", "admin", "Admin", TENANT_ID, List.of("role_admin"), DataScope.ALL, "10086001"));
        when(permissionDecisionClient.enforce(anyString(), eq(TENANT_ID), anyString())).thenReturn(true);
    }

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    void createMarketSuccess() throws Exception {
        when(idGenerator.nextId()).thenReturn(9101L);
        when(idGenerator.nextBizCode("GM")).thenReturn("GM-260824-000001");

        mockMvc.perform(post("/api/v1/marketdata/markets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"countryCode":"US","region":"NA","currency":"USD","language":"en"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("0"))
                .andExpect(jsonPath("$.data.countryCode").value("US"))
                .andExpect(jsonPath("$.data.bizCode").value("GM-260824-000001"))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));

        verify(marketMapper).insert(any(GmMarket.class));
    }

    @Test
    void createMarketMissingCountryCode() throws Exception {
        mockMvc.perform(post("/api/v1/marketdata/markets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"region":"NA"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("countryCode is required"));
    }

    @Test
    void listMarketsPagination() throws Exception {
        GmMarket market = sampleMarket();
        Page<GmMarket> page = new Page<>(1, 20);
        page.setRecords(List.of(market));
        page.setTotal(1);
        when(marketMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/marketdata/markets").param("pageNo", "1").param("pageSize", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].countryCode").value("US"));
    }

    @Test
    void getMarketDetail() throws Exception {
        when(marketMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(sampleMarket());

        mockMvc.perform(get("/api/v1/marketdata/markets/9101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(9101))
                .andExpect(jsonPath("$.data.countryCode").value("US"));
    }

    @Test
    void deleteMarket() throws Exception {
        when(marketMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(sampleMarket());
        when(marketMapper.deleteById(anyLong())).thenReturn(1);

        mockMvc.perform(delete("/api/v1/marketdata/markets/9101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.deleted").value(true));
    }

    private static GmMarket sampleMarket() {
        GmMarket market = new GmMarket();
        market.setId(9101L);
        market.setTenantId(TENANT_ID);
        market.setBizCode("GM-260824-000001");
        market.setCountryCode("US");
        market.setRegion("NA");
        market.setCurrency("USD");
        market.setNameI18n("{\"zh-CN\":\"美国\"}");
        market.setStatus("ACTIVE");
        return market;
    }
}
