package com.lingxi.biz.service.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lingxi.starter.core.exception.BizException;
import com.lingxi.starter.core.result.ErrorCode;
import com.lingxi.starter.mybatis.domain.BaseEntity;

/**
 * 服务工单（业务运营中心-服务域核心实体）。
 * 状态机：OPEN -> IN_PROGRESS -> RESOLVED -> CLOSED，允许 RESOLVED 回退 IN_PROGRESS。
 */
@TableName(value = "svc_ticket", schema = "lingxi_biz")
public class SvcTicket extends BaseEntity {

    private String bizCode;
    private String title;
    private String customerName;
    private String channel;
    private String priority;
    private String status;
    private Long assigneeId;
    private String description;
    private java.time.Instant resolvedAt;

    public static final String STATUS_OPEN = "OPEN";
    public static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    public static final String STATUS_RESOLVED = "RESOLVED";
    public static final String STATUS_CLOSED = "CLOSED";

    public void advanceTo(String next) {
        String current = this.status == null ? STATUS_OPEN : this.status;
        boolean legal = switch (current) {
            case STATUS_OPEN -> next.equals(STATUS_IN_PROGRESS) || next.equals(STATUS_RESOLVED);
            case STATUS_IN_PROGRESS -> next.equals(STATUS_RESOLVED) || next.equals(STATUS_OPEN);
            case STATUS_RESOLVED -> next.equals(STATUS_CLOSED) || next.equals(STATUS_IN_PROGRESS);
            case STATUS_CLOSED -> false;
            default -> false;
        };
        if (!legal) {
            throw new BizException(ErrorCode.BIZ_ERROR,
                    "illegal ticket status transition: " + current + " -> " + next);
        }
        this.status = next;
    }

    public String getBizCode() {
        return bizCode;
    }

    public void setBizCode(String bizCode) {
        this.bizCode = bizCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getAssigneeId() {
        return assigneeId;
    }

    public void setAssigneeId(Long assigneeId) {
        this.assigneeId = assigneeId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public java.time.Instant getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(java.time.Instant resolvedAt) {
        this.resolvedAt = resolvedAt;
    }
}
