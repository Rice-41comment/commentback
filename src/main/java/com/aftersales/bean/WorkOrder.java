package com.aftersales.bean;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class WorkOrder {
    private Long id;
    private String orderNo;
    private Long requestId;
    private Long engineerId;
    private String serviceType;
    private LocalDateTime planVisitAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private BigDecimal totalCost;
    private String status;         // PENDING/ACCEPTED/DISPATCHED/IN_PROGRESS/SERVED/COMPLETED
    private String solution;
    private String remark;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }

    public Long getRequestId() { return requestId; }
    public void setRequestId(Long requestId) { this.requestId = requestId; }

    public Long getEngineerId() { return engineerId; }
    public void setEngineerId(Long engineerId) { this.engineerId = engineerId; }

    public String getServiceType() { return serviceType; }
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }

    public LocalDateTime getPlanVisitAt() { return planVisitAt; }
    public void setPlanVisitAt(LocalDateTime planVisitAt) { this.planVisitAt = planVisitAt; }

    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    public BigDecimal getTotalCost() { return totalCost; }
    public void setTotalCost(BigDecimal totalCost) { this.totalCost = totalCost; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getSolution() { return solution; }
    public void setSolution(String solution) { this.solution = solution; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}