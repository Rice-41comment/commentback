package com.aftersales.service;

import com.aftersales.bean.Product;
import com.aftersales.common.ServiceException;
import com.aftersales.dao.ProductDAO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;

public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);
    private final ProductDAO dao = new ProductDAO();

    public Product getById(Long id) {
        try {
            return dao.findById(id);
        } catch (SQLException e) {
            log.error("查询产品失败 id={}", id, e);
            throw new ServiceException("查询产品失败");
        }
    }

    public Product getBySerialNo(String serialNo) {
        try {
            return dao.findBySerialNo(serialNo);
        } catch (SQLException e) {
            log.error("按序列号查询产品失败 serialNo={}", serialNo, e);
            throw new ServiceException("查询产品失败");
        }
    }

    public List<Product> listAll() {
        try {
            return dao.findAll();
        } catch (SQLException e) {
            log.error("查询产品列表失败", e);
            throw new ServiceException("查询产品列表失败");
        }
    }

    public List<Product> listByCustomerId(Long customerId) {
        try {
            return dao.findByCustomerId(customerId);
        } catch (SQLException e) {
            log.error("按客户查询产品失败 customerId={}", customerId, e);
            throw new ServiceException("查询产品失败");
        }
    }

    public List<Product> search(String keyword) {
        try {
            if (keyword == null || keyword.trim().isEmpty()) {
                return dao.findAll();
            }
            return dao.findByKeyword(keyword.trim());
        } catch (SQLException e) {
            log.error("搜索产品失败 keyword={}", keyword, e);
            throw new ServiceException("搜索产品失败");
        }
    }

    public boolean save(Product p) {
        try {
            if (p.getStatus() == null) p.setStatus("ON_SALE");
            if (p.getName() == null || p.getName().trim().isEmpty()) {
                throw new ServiceException(400, "产品名称不能为空");
            }
            if (p.getSerialNo() == null || p.getSerialNo().trim().isEmpty()) {
                throw new ServiceException(400, "产品序列号不能为空");
            }
            boolean ok = dao.insert(p) > 0;
            log.info("创建产品: name={}, serialNo={}, result={}", p.getName(), p.getSerialNo(), ok);
            return ok;
        } catch (ServiceException e) {
            throw e;
        } catch (SQLException e) {
            log.error("创建产品失败", e);
            throw new ServiceException("创建产品失败");
        }
    }

    public boolean update(Product p) {
        try {
            boolean ok = dao.update(p) > 0;
            log.info("更新产品 id={}, result={}", p.getId(), ok);
            return ok;
        } catch (SQLException e) {
            log.error("更新产品失败 id={}", p.getId(), e);
            throw new ServiceException("更新产品失败");
        }
    }

    public boolean delete(Long id) {
        try {
            boolean ok = dao.deleteById(id) > 0;
            log.info("删除产品 id={}, result={}", id, ok);
            return ok;
        } catch (SQLException e) {
            log.error("删除产品失败 id={}", id, e);
            throw new ServiceException("删除产品失败");
        }
    }
}