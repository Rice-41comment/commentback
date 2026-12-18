package com.aftersales.service;

import com.aftersales.bean.Engineer;
import com.aftersales.common.ServiceException;
import com.aftersales.dao.EngineerDAO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;

public class EngineerService {

    private static final Logger log = LoggerFactory.getLogger(EngineerService.class);
    private final EngineerDAO dao = new EngineerDAO();

    public Engineer getById(Long id) {
        try {
            return dao.findById(id);
        } catch (SQLException e) {
            log.error("查询工程师失败 id={}", id, e);
            throw new ServiceException("查询工程师失败");
        }
    }

    public List<Engineer> listAll() {
        try {
            return dao.findAll();
        } catch (SQLException e) {
            log.error("查询工程师列表失败", e);
            throw new ServiceException("查询工程师列表失败");
        }
    }

    public List<Engineer> listIdle() {
        try {
            return dao.findIdle();
        } catch (SQLException e) {
            log.error("查询空闲工程师失败", e);
            throw new ServiceException("查询空闲工程师失败");
        }
    }

    public List<Engineer> listByStatus(String status) {
        try {
            return dao.findByStatus(status);
        } catch (SQLException e) {
            log.error("按状态查询工程师失败 status={}", status, e);
            throw new ServiceException("查询工程师失败");
        }
    }

    public List<Engineer> recommend(String region, String skill) {
        try {
            return dao.findByRegionAndSkill(region, skill);
        } catch (SQLException e) {
            log.error("推荐工程师失败 region={}, skill={}", region, skill, e);
            throw new ServiceException("推荐工程师失败");
        }
    }

    public boolean save(Engineer e) {
        try {
            if (e.getStatus() == null) e.setStatus("IDLE");
            if (e.getWorkload() == null) e.setWorkload(0);
            if (e.getName() == null || e.getName().trim().isEmpty()) {
                throw new ServiceException(400, "工程师姓名不能为空");
            }
            boolean ok = dao.insert(e) > 0;
            log.info("创建工程师: name={}, result={}", e.getName(), ok);
            return ok;
        } catch (ServiceException ex) {
            throw ex;
        } catch (SQLException ex) {
            log.error("创建工程师失败", ex);
            throw new ServiceException("创建工程师失败");
        }
    }

    public boolean update(Engineer e) {
        try {
            boolean ok = dao.update(e) > 0;
            log.info("更新工程师 id={}, result={}", e.getId(), ok);
            return ok;
        } catch (SQLException ex) {
            log.error("更新工程师失败 id={}", e.getId(), ex);
            throw new ServiceException("更新工程师失败");
        }
    }

    public boolean updateStatus(Long id, String status) {
        try {
            Engineer e = dao.findById(id);
            if (e == null) throw new ServiceException(404, "工程师不存在");
            e.setStatus(status);
            boolean ok = dao.update(e) > 0;
            log.info("更新工程师状态 id={}, status={}, result={}", id, status, ok);
            return ok;
        } catch (ServiceException ex) {
            throw ex;
        } catch (SQLException ex) {
            log.error("更新工程师状态失败 id={}", id, ex);
            throw new ServiceException("更新工程师状态失败");
        }
    }

    public boolean delete(Long id) {
        try {
            boolean ok = dao.deleteById(id) > 0;
            log.info("删除工程师 id={}, result={}", id, ok);
            return ok;
        } catch (SQLException e) {
            log.error("删除工程师失败 id={}", id, e);
            throw new ServiceException("删除工程师失败");
        }
    }
}