package com.lingxi.biz.service.app;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lingxi.biz.service.domain.SvcTicket;
import com.lingxi.biz.service.infra.mapper.SvcTicketMapper;
import com.lingxi.id.api.IdGenerator;
import com.lingxi.starter.core.security.DataScope;
import com.lingxi.starter.core.security.UserContext;
import com.lingxi.starter.security.permission.PermissionDecisionClient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ServiceController.class)
@AutoConfigureMockMvc(addFilters = false)
class ServiceControllerTest {

    private static final Long TENANT_ID = 10086L;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SvcTicketMapper ticketMapper;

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
    void createTicketSuccess() throws Exception {
        when(idGenerator.nextId()).thenReturn(9001L);
        when(idGenerator.nextBizCode("SVT")).thenReturn("SVT-260824-000001");

        mockMvc.perform(post("/api/v1/service/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Inverter warranty claim","customerName":"NovaTech GmbH","channel":"EMAIL"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("0"))
                .andExpect(jsonPath("$.data.title").value("Inverter warranty claim"))
                .andExpect(jsonPath("$.data.bizCode").value("SVT-260824-000001"))
                .andExpect(jsonPath("$.data.status").value("OPEN"));

        verify(ticketMapper).insert(any(SvcTicket.class));
    }

    @Test
    void createTicketMissingTitleReturnsError() throws Exception {
        mockMvc.perform(post("/api/v1/service/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerName":"NovaTech GmbH"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("title is required"));
    }

    @Test
    void listTicketsPagination() throws Exception {
        SvcTicket ticket = sampleTicket();
        Page<SvcTicket> page = new Page<>(1, 20);
        page.setRecords(List.of(ticket));
        page.setTotal(1);
        when(ticketMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/service/tickets").param("pageNo", "1").param("pageSize", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].title").value("Inverter warranty claim"));
    }

    @Test
    void getTicketDetail() throws Exception {
        when(ticketMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(sampleTicket());

        mockMvc.perform(get("/api/v1/service/tickets/9001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(9001))
                .andExpect(jsonPath("$.data.title").value("Inverter warranty claim"));
    }

    @Test
    void patchTicketTransition() throws Exception {
        SvcTicket existing = sampleTicket();
        when(ticketMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(existing);
        when(ticketMapper.updateById(any(SvcTicket.class))).thenReturn(1);

        mockMvc.perform(patch("/api/v1/service/tickets/9001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"IN_PROGRESS"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("IN_PROGRESS"));

        ArgumentCaptor<SvcTicket> captor = ArgumentCaptor.forClass(SvcTicket.class);
        verify(ticketMapper).updateById(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo("IN_PROGRESS");
    }

    @Test
    void deleteTicket() throws Exception {
        when(ticketMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(sampleTicket());
        when(ticketMapper.deleteById(anyLong())).thenReturn(1);

        mockMvc.perform(delete("/api/v1/service/tickets/9001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.deleted").value(true));
    }

    private static SvcTicket sampleTicket() {
        SvcTicket ticket = new SvcTicket();
        ticket.setId(9001L);
        ticket.setTenantId(TENANT_ID);
        ticket.setBizCode("SVT-260824-000001");
        ticket.setTitle("Inverter warranty claim");
        ticket.setCustomerName("NovaTech GmbH");
        ticket.setChannel("EMAIL");
        ticket.setPriority("MEDIUM");
        ticket.setStatus(SvcTicket.STATUS_OPEN);
        ticket.setResolvedAt(Instant.now());
        return ticket;
    }
}
