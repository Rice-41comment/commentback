package com.aftersales.dao;

import com.aftersales.bean.Product;

import java.sql.SQLException;
import java.util.List;

public class ProductDAO extends BaseDAO<Product> {

    public int insert(Product p) throws SQLException {
        String sql = "INSERT INTO product(name, model, category, price, serial_no, customer_id, status) VALUES(?,?,?,?,?,?,?)";
        return insert(sql, p.getName(), p.getModel(), p.getCategory(), p.getPrice(), p.getSerialNo(), p.getCustomerId(), p.getStatus());
    }

    public int update(Product p) throws SQLException {
        String sql = "UPDATE product SET name=?, model=?, category=?, price=?, serial_no=?, customer_id=?, status=? WHERE id=?";
        return update(sql, p.getName(), p.getModel(), p.getCategory(), p.getPrice(), p.getSerialNo(), p.getCustomerId(), p.getStatus(), p.getId());
    }

    public int deleteById(Long id) throws SQLException {
        return delete("DELETE FROM product WHERE id=?", id);
    }

    public Product findById(Long id) throws SQLException {
        return queryOne("SELECT * FROM product WHERE id=?", Product.class, id);
    }

    public Product findBySerialNo(String serialNo) throws SQLException {
        return queryOne("SELECT * FROM product WHERE serial_no=?", Product.class, serialNo);
    }

    public List<Product> findAll() throws SQLException {
        return queryList("SELECT * FROM product ORDER BY id DESC", Product.class);
    }

    public List<Product> findByCustomerId(Long customerId) throws SQLException {
        return queryList("SELECT * FROM product WHERE customer_id=? ORDER BY id DESC", Product.class, customerId);
    }

    public List<Product> findByKeyword(String keyword) throws SQLException {
        String like = "%" + keyword + "%";
        String sql = "SELECT * FROM product WHERE name LIKE ? OR model LIKE ? OR serial_no LIKE ? ORDER BY id DESC";
        return queryList(sql, Product.class, like, like, like);
    }
}