package com.aftersales.service;

import com.aftersales.bean.Engineer;
import com.aftersales.bean.ServiceRequest;
import com.aftersales.common.ServiceException;
import com.aftersales.dao.EngineerDAO;
import com.aftersales.dao.ServiceRequestDAO;
import com.aftersales.util.DBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ServiceRequestService {

    private static final Logger log = LoggerFactory.getLogger(ServiceRequestService.class);
    private final ServiceRequestDAO dao = new ServiceRequestDAO();
    private final EngineerDAO engineerDAO = new EngineerDAO();

    public ServiceRequest getById(Long id) {
        try {
            return dao.findById(id);
        } catch (SQLException e) {
            log.error("查询服务请求失败 id={}", id, e);
            throw new ServiceException("查询服务请求失败");
        }
    }

    public ServiceRequest getByRequestNo(String requestNo) {
        try {
            return dao.findByRequestNo(requestNo);
        } catch (SQLException e) {
            log.error("按请求号查询失败 requestNo={}", requestNo, e);
            throw new ServiceException("查询服务请求失败");
        }
    }

    public List<ServiceRequest> listAll() {
        try {
            return dao.findAll();
        } catch (SQLException e) {
            log.error("查询服务请求列表失败", e);
            throw new ServiceException("查询服务请求列表失败");
        }
    }

    public List<ServiceRequest> listByStatus(String status) {
        try {
            return dao.findByStatus(status);
        } catch (SQLException e) {
            log.error("按状态查询服务请求失败 status={}", status, e);
            throw new ServiceException("查询服务请求失败");
        }
    }

    public List<ServiceRequest> listPending() {
        try {
            return dao.findPending();
        } catch (SQLException e) {
            log.error("查询待处理请求失败", e);
            throw new ServiceException("查询待处理请求失败");
        }
    }

    public List<ServiceRequest> listByCustomerId(Long customerId) {
        try {
            return dao.findByCustomerId(customerId);
        } catch (SQLException e) {
            log.error("按客户查询服务请求失败 customerId={}", customerId, e);
            throw new ServiceException("查询服务请求失败");
        }
    }

    public List<ServiceRequest> listByEngineerId(Long engineerId) {
        try {
            return dao.findByEngineerId(engineerId);
        } catch (SQLException e) {
            log.error("按工程师查询服务请求失败 engineerId={}", engineerId, e);
            throw new ServiceException("查询服务请求失败");
        }
    }

    private String generateRequestNo() {
        return "SR-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
    }

    public boolean save(ServiceRequest r) {
        try {
            if (r.getRequestNo() == null || r.getRequestNo().isEmpty()) {
                r.setRequestNo(generateRequestNo());
            }
            if (r.getStatus() == null) r.setStatus("PENDING");
            if (r.getCustomerId() == null) {
                throw new ServiceException(400, "客户ID不能为空");
            }
            if (r.getServiceType() == null) {
                throw new ServiceException(400, "服务类型不能为空");
            }
            boolean ok = dao.insert(r) > 0;
            log.info("创建服务请求: requestNo={}, customerId={}, result={}", r.getRequestNo(), r.getCustomerId(), ok);
            return ok;
        } catch (ServiceException e) {
            throw e;
        } catch (SQLException e) {
            log.error("创建服务请求失败", e);
            throw new ServiceException("创建服务请求失败");
        }
    }

    public boolean update(ServiceRequest r) {
        try {
            boolean ok = dao.update(r) > 0;
            log.info("更新服务请求 id={}, result={}", r.getId(), ok);
            return ok;
        } catch (SQLException e) {
            log.error("更新服务请求失败 id={}", r.getId(), e);
            throw new ServiceException("更新服务请求失败");
        }
    }

    public boolean assign(Long requestId, Long engineerId) {
        try {
            DBUtil.beginTransaction();
            try {
                ServiceRequest r = dao.findById(requestId);
                if (r == null) throw new ServiceException(404, "服务请求不存在");
                if (!"PENDING".equals(r.getStatus())) {
                    throw new ServiceException(400, "当前状态不允许指派，状态为: " + r.getStatus());
                }
                Engineer e = engineerDAO.findById(engineerId);
                if (e == null) throw new ServiceException(404, "工程师不存在");
                if ("OFF".equals(e.getStatus())) {
                    throw new ServiceException(400, "工程师已离岗，无法指派");
                }
                dao.assignEngineer(requestId, engineerId);
                e.setStatus("BUSY");
                e.setWorkload(e.getWorkload() == null ? 1 : e.getWorkload() + 1);
                engineerDAO.update(e);
                DBUtil.commit();
                log.info("指派工程师: requestId={}, engineerId={}", requestId, engineerId);
                return true;
            } catch (Exception ex) {
                DBUtil.rollback();
                throw ex;
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception ex) {
            log.error("指派工程师失败 requestId={}, engineerId={}", requestId, engineerId, ex);
            throw new ServiceException("指派工程师失败");
        }
    }

    public boolean updateStatus(Long id, String status) {
        try {
            boolean ok = dao.updateStatus(id, status) > 0;
            log.info("更新服务请求状态 id={}, status={}, result={}", id, status, ok);
            return ok;
        } catch (SQLException e) {
            log.error("更新服务请求状态失败 id={}", id, e);
            throw new ServiceException("更新状态失败");
        }
    }

    public boolean close(Long id) {
        try {
            DBUtil.beginTransaction();
            try {
                ServiceRequest r = dao.findById(id);
                if (r == null) throw new ServiceException(404, "服务请求不存在");
                if (r.getEngineerId() != null) {
                    Engineer e = engineerDAO.findById(r.getEngineerId());
                    if (e != null) {
                        int wl = e.getWorkload() == null ? 0 : e.getWorkload();
                        e.setWorkload(Math.max(0, wl - 1));
                        if (e.getWorkload() == 0) e.setStatus("IDLE");
                        engineerDAO.update(e);
                    }
                }
                dao.close(id);
                DBUtil.commit();
                log.info("关闭服务请求 id={}", id);
                return true;
            } catch (Exception ex) {
                DBUtil.rollback();
                throw ex;
            }
        } catch (ServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("关闭服务请求失败 id={}", id, ex);
            throw new ServiceException("关闭服务请求失败");
        }
    }

    public boolean delete(Long id) {
        try {
            boolean ok = dao.deleteById(id) > 0;
            log.info("删除服务请求 id={}, result={}", id, ok);
            return ok;
        } catch (SQLException e) {
            log.error("删除服务请求失败 id={}", id, e);
            throw new ServiceException("删除服务请求失败");
        }
    }

    public Long countByStatus(String status) {
        try {
            return dao.countByStatus(status);
        } catch (SQLException e) {
            log.error("统计请求数量失败 status={}", status, e);
            throw new ServiceException("统计请求数量失败");
        }
    }
}