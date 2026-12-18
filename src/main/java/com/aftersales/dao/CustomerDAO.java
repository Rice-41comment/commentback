package com.aftersales.dao;

import com.aftersales.bean.Customer;

import java.sql.SQLException;
import java.util.List;

public class CustomerDAO extends BaseDAO<Customer> {

    public int insert(Customer c) throws SQLException {
        String sql = "INSERT INTO customer(name, contact_name, phone, email, address, level) VALUES(?,?,?,?,?,?)";
        return insert(sql, c.getName(), c.getContactName(), c.getPhone(), c.getEmail(), c.getAddress(), c.getLevel());
    }

    public int update(Customer c) throws SQLException {
        String sql = "UPDATE customer SET name=?, contact_name=?, phone=?, email=?, address=?, level=? WHERE id=?";
        return update(sql, c.getName(), c.getContactName(), c.getPhone(), c.getEmail(), c.getAddress(), c.getLevel(), c.getId());
    }

    public int deleteById(Long id) throws SQLException {
        return delete("DELETE FROM customer WHERE id=?", id);
    }

    public Customer findById(Long id) throws SQLException {
        return queryOne("SELECT * FROM customer WHERE id=?", Customer.class, id);
    }

    public List<Customer> findAll() throws SQLException {
        return queryList("SELECT * FROM customer ORDER BY id DESC", Customer.class);
    }

    public List<Customer> findByKeyword(String keyword) throws SQLException {
        String like = "%" + keyword + "%";
        String sql = "SELECT * FROM customer WHERE name LIKE ? OR contact_name LIKE ? OR phone LIKE ? ORDER BY id DESC";
        return queryList(sql, Customer.class, like, like, like);
    }

    public Long countByPhone(String phone) throws SQLException {
        return queryScalar("SELECT COUNT(*) FROM customer WHERE phone=?", phone);
    }
}