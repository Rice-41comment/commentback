package com.aftersales.service;

import com.aftersales.bean.Customer;
import com.aftersales.common.ServiceException;
import com.aftersales.dao.CustomerDAO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;

public class CustomerService {

    private static final Logger log = LoggerFactory.getLogger(CustomerService.class);
    private final CustomerDAO dao = new CustomerDAO();

    public Customer getById(Long id) {
        try {
            return dao.findById(id);
        } catch (SQLException e) {
            log.error("查询客户失败 id={}", id, e);
            throw new ServiceException("查询客户失败");
        }
    }

    public List<Customer> listAll() {
        try {
            return dao.findAll();
        } catch (SQLException e) {
            log.error("查询客户列表失败", e);
            throw new ServiceException("查询客户列表失败");
        }
    }

    public List<Customer> search(String keyword) {
        try {
            if (keyword == null || keyword.trim().isEmpty()) {
                return dao.findAll();
            }
            return dao.findByKeyword(keyword.trim());
        } catch (SQLException e) {
            log.error("搜索客户失败 keyword={}", keyword, e);
            throw new ServiceException("搜索客户失败");
        }
    }

    public boolean save(Customer c) {
        try {
            if (c.getLevel() == null) c.setLevel("NORMAL");
            if (c.getName() == null || c.getName().trim().isEmpty()) {
                throw new ServiceException(400, "客户名称不能为空");
            }
            if (c.getPhone() == null || c.getPhone().trim().isEmpty()) {
                throw new ServiceException(400, "联系电话不能为空");
            }
            boolean ok = dao.insert(c) > 0;
            log.info("创建客户: name={}, phone={}, result={}", c.getName(), c.getPhone(), ok);
            return ok;
        } catch (ServiceException e) {
            throw e;
        } catch (SQLException e) {
            log.error("创建客户失败", e);
            throw new ServiceException("创建客户失败");
        }
    }

    public boolean update(Customer c) {
        try {
            boolean ok = dao.update(c) > 0;
            log.info("更新客户 id={}, result={}", c.getId(), ok);
            return ok;
        } catch (SQLException e) {
            log.error("更新客户失败 id={}", c.getId(), e);
            throw new ServiceException("更新客户失败");
        }
    }

    public boolean delete(Long id) {
        try {
            boolean ok = dao.deleteById(id) > 0;
            log.info("删除客户 id={}, result={}", id, ok);
            return ok;
        } catch (SQLException e) {
            log.error("删除客户失败 id={}", id, e);
            throw new ServiceException("删除客户失败");
        }
    }
}