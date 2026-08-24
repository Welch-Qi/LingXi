package com.lingxi.biz.service.app;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lingxi.biz.service.domain.SvcTicket;
import com.lingxi.biz.service.infra.mapper.SvcTicketMapper;
import com.lingxi.id.api.IdGenerator;
import com.lingxi.starter.core.exception.BizException;
import com.lingxi.starter.core.result.ErrorCode;
import com.lingxi.starter.core.result.Result;
import com.lingxi.starter.core.security.UserContext;
import com.lingxi.starter.core.tenant.TenantContext;
import com.lingxi.starter.security.annotation.RequirePermission;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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
@RequestMapping("/api/v1/service")
public class ServiceController {

    private final SvcTicketMapper ticketMapper;
    private final IdGenerator idGenerator;

    public ServiceController(SvcTicketMapper ticketMapper, IdGenerator idGenerator) {
        this.ticketMapper = ticketMapper;
        this.idGenerator = idGenerator;
    }

    @GetMapping("/tickets")
    @RequirePermission("svc:ticket:manage")
    public Result<Map<String, Object>> tickets(
            @RequestParam(defaultValue = "1") long pageNo,
            @RequestParam(defaultValue = "20") long pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status) {
        Long tenantId = resolveTenantId();
        LambdaQueryWrapper<SvcTicket> wrapper = new LambdaQueryWrapper<SvcTicket>()
                .eq(SvcTicket::getTenantId, tenantId)
                .orderByDesc(SvcTicket::getId);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SvcTicket::getTitle, keyword)
                    .or().like(SvcTicket::getCustomerName, keyword));
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(SvcTicket::getStatus, status);
        }
        Page<SvcTicket> page = ticketMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
        return Result.ok(pageResult(page));
    }

    @GetMapping("/tickets/{id}")
    @RequirePermission("svc:ticket:manage")
    public Result<SvcTicket> ticket(@PathVariable Long id) {
        return Result.ok(requireTicket(resolveTenantId(), id));
    }

    @PostMapping("/tickets")
    @RequirePermission("svc:ticket:manage")
    public Result<SvcTicket> createTicket(@RequestBody SvcTicket body) {
        Long tenantId = resolveTenantId();
        if (!StringUtils.hasText(body.getTitle())) {
            return Result.fail("BAD_REQUEST", "title is required");
        }
        body.setId(idGenerator.nextId());
        body.setTenantId(tenantId);
        if (!StringUtils.hasText(body.getBizCode())) {
            body.setBizCode(idGenerator.nextBizCode("SVT"));
        }
        if (!StringUtils.hasText(body.getStatus())) {
            body.setStatus(SvcTicket.STATUS_OPEN);
        }
        if (!StringUtils.hasText(body.getPriority())) {
            body.setPriority("MEDIUM");
        }
        ticketMapper.insert(body);
        return Result.ok(body);
    }

    @PutMapping("/tickets/{id}")
    @RequirePermission("svc:ticket:manage")
    public Result<SvcTicket> updateTicket(@PathVariable Long id, @RequestBody SvcTicket body) {
        Long tenantId = resolveTenantId();
        SvcTicket existing = requireTicket(tenantId, id);
        if (StringUtils.hasText(body.getTitle())) {
            existing.setTitle(body.getTitle());
        }
        if (StringUtils.hasText(body.getCustomerName())) {
            existing.setCustomerName(body.getCustomerName());
        }
        if (StringUtils.hasText(body.getChannel())) {
            existing.setChannel(body.getChannel());
        }
        if (StringUtils.hasText(body.getPriority())) {
            existing.setPriority(body.getPriority());
        }
        if (StringUtils.hasText(body.getDescription())) {
            existing.setDescription(body.getDescription());
        }
        if (body.getAssigneeId() != null) {
            existing.setAssigneeId(body.getAssigneeId());
        }
        ticketMapper.updateById(existing);
        return Result.ok(existing);
    }

    @PatchMapping("/tickets/{id}")
    @RequirePermission("svc:ticket:manage")
    public Result<SvcTicket> patchTicket(@PathVariable Long id, @RequestBody SvcTicket body) {
        Long tenantId = resolveTenantId();
        SvcTicket existing = requireTicket(tenantId, id);
        if (StringUtils.hasText(body.getStatus()) && !body.getStatus().equals(existing.getStatus())) {
            existing.advanceTo(body.getStatus());
            touchResolvedAt(existing);
        }
        if (StringUtils.hasText(body.getTitle())) {
            existing.setTitle(body.getTitle());
        }
        if (StringUtils.hasText(body.getCustomerName())) {
            existing.setCustomerName(body.getCustomerName());
        }
        if (StringUtils.hasText(body.getChannel())) {
            existing.setChannel(body.getChannel());
        }
        if (StringUtils.hasText(body.getPriority())) {
            existing.setPriority(body.getPriority());
        }
        if (StringUtils.hasText(body.getDescription())) {
            existing.setDescription(body.getDescription());
        }
        if (body.getAssigneeId() != null) {
            existing.setAssigneeId(body.getAssigneeId());
        }
        ticketMapper.updateById(existing);
        return Result.ok(existing);
    }

    @PostMapping("/tickets/{id}/transition")
    @RequirePermission("svc:ticket:manage")
    public Result<SvcTicket> transition(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Long tenantId = resolveTenantId();
        SvcTicket existing = requireTicket(tenantId, id);
        String next = body.get("status");
        if (!StringUtils.hasText(next)) {
            return Result.fail("BAD_REQUEST", "status is required");
        }
        existing.advanceTo(next);
        touchResolvedAt(existing);
        ticketMapper.updateById(existing);
        return Result.ok(existing);
    }

    @DeleteMapping("/tickets/{id}")
    @RequirePermission("svc:ticket:manage")
    public Result<Map<String, Object>> deleteTicket(@PathVariable Long id) {
        requireTicket(resolveTenantId(), id);
        ticketMapper.deleteById(id);
        return Result.ok(Map.of("deleted", true, "id", id));
    }

    private void touchResolvedAt(SvcTicket ticket) {
        if (SvcTicket.STATUS_RESOLVED.equals(ticket.getStatus())
                || SvcTicket.STATUS_CLOSED.equals(ticket.getStatus())) {
            ticket.setResolvedAt(java.time.Instant.now());
        }
    }

    private SvcTicket requireTicket(Long tenantId, Long id) {
        SvcTicket row = ticketMapper.selectOne(new LambdaQueryWrapper<SvcTicket>()
                .eq(SvcTicket::getId, id).eq(SvcTicket::getTenantId, tenantId));
        if (row == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "ticket not found");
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
