package com.aftersales.service;

import com.aftersales.bean.ServiceRequest;
import com.aftersales.bean.WorkOrder;
import com.aftersales.common.ServiceException;
import com.aftersales.dao.ServiceRequestDAO;
import com.aftersales.dao.WorkOrderDAO;
import com.aftersales.util.DBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class WorkOrderService {

    private static final Logger log = LoggerFactory.getLogger(WorkOrderService.class);
    private final WorkOrderDAO dao = new WorkOrderDAO();
    private final ServiceRequestDAO requestDAO = new ServiceRequestDAO();

    public WorkOrder getById(Long id) {
        try {
            return dao.findById(id);
        } catch (SQLException e) {
            log.error("查询工单失败 id={}", id, e);
            throw new ServiceException("查询工单失败");
        }
    }

    public WorkOrder getByOrderNo(String orderNo) {
        try {
            return dao.findByOrderNo(orderNo);
        } catch (SQLException e) {
            log.error("按工单号查询失败 orderNo={}", orderNo, e);
            throw new ServiceException("查询工单失败");
        }
    }

    public WorkOrder getByRequestId(Long requestId) {
        try {
            return dao.findByRequestId(requestId);
        } catch (SQLException e) {
            log.error("按请求ID查询工单失败 requestId={}", requestId, e);
            throw new ServiceException("查询工单失败");
        }
    }

    public List<WorkOrder> listAll() {
        try {
            return dao.findAll();
        } catch (SQLException e) {
            log.error("查询工单列表失败", e);
            throw new ServiceException("查询工单列表失败");
        }
    }

    public List<WorkOrder> listByEngineerId(Long engineerId) {
        try {
            return dao.findByEngineerId(engineerId);
        } catch (SQLException e) {
            log.error("按工程师查询工单失败 engineerId={}", engineerId, e);
            throw new ServiceException("查询工单失败");
        }
    }

    public List<WorkOrder> listByStatus(String status) {
        try {
            return dao.findByStatus(status);
        } catch (SQLException e) {
            log.error("按状态查询工单失败 status={}", status, e);
            throw new ServiceException("查询工单失败");
        }
    }

    private String generateOrderNo() {
        return "WO-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
    }

    public boolean save(WorkOrder wo) {
        try {
            if (wo.getOrderNo() == null || wo.getOrderNo().isEmpty()) {
                wo.setOrderNo(generateOrderNo());
            }
            if (wo.getStatus() == null) wo.setStatus("PENDING");
            if (wo.getRequestId() == null) {
                throw new ServiceException(400, "服务请求ID不能为空");
            }
            if (wo.getEngineerId() == null) {
                throw new ServiceException(400, "工程师ID不能为空");
            }
            boolean ok = dao.insert(wo) > 0;
            if (ok) {
                ServiceRequest r = requestDAO.findById(wo.getRequestId());
                if (r != null && "ASSIGNED".equals(r.getStatus())) {
                    requestDAO.updateStatus(r.getId(), "PROCESSING");
                }
            }
            log.info("创建工单: orderNo={}, requestId={}, engineerId={}, result={}",
                    wo.getOrderNo(), wo.getRequestId(), wo.getEngineerId(), ok);
            return ok;
        } catch (ServiceException e) {
            throw e;
        } catch (SQLException e) {
            log.error("创建工单失败", e);
            throw new ServiceException("创建工单失败");
        }
    }

    public boolean update(WorkOrder wo) {
        try {
            boolean ok = dao.update(wo) > 0;
            log.info("更新工单 id={}, result={}", wo.getId(), ok);
            return ok;
        } catch (SQLException e) {
            log.error("更新工单失败 id={}", wo.getId(), e);
            throw new ServiceException("更新工单失败");
        }
    }

    public boolean startWork(Long id) {
        try {
            boolean ok = dao.startWork(id) > 0;
            if (!ok) throw new ServiceException(404, "工单不存在");
            log.info("开始服务 id={}", id);
            return true;
        } catch (ServiceException e) {
            throw e;
        } catch (SQLException e) {
            log.error("开始服务失败 id={}", id, e);
            throw new ServiceException("开始服务失败");
        }
    }

    public boolean completeWork(Long id) {
        try {
            DBUtil.beginTransaction();
            try {
                boolean ok = dao.completeWork(id) > 0;
                if (!ok) throw new ServiceException(404, "工单不存在");
                WorkOrder wo = dao.findById(id);
                if (wo != null) {
                    ServiceRequest r = requestDAO.findById(wo.getRequestId());
                    if (r != null) {
                        requestDAO.updateStatus(r.getId(), "COMPLETED");
                    }
                }
                DBUtil.commit();
                log.info("完成服务 id={}", id);
                return true;
            } catch (Exception ex) {
                DBUtil.rollback();
                throw ex;
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("完成服务失败 id={}", id, e);
            throw new ServiceException("完成服务失败");
        }
    }

    public boolean delete(Long id) {
        try {
            boolean ok = dao.deleteById(id) > 0;
            log.info("删除工单 id={}, result={}", id, ok);
            return ok;
        } catch (SQLException e) {
            log.error("删除工单失败 id={}", id, e);
            throw new ServiceException("删除工单失败");
        }
    }
}