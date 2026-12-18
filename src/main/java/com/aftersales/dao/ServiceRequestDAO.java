package com.aftersales.dao;

import com.aftersales.bean.ServiceRequest;

import java.sql.SQLException;
import java.util.List;

public class ServiceRequestDAO extends BaseDAO<ServiceRequest> {

    public int insert(ServiceRequest r) throws SQLException {
        String sql = "INSERT INTO service_request(request_no, customer_id, product_id, serial_no, service_type, description, urgency, contact_name, contact_phone) VALUES(?,?,?,?,?,?,?,?,?)";
        return insert(sql, r.getRequestNo(), r.getCustomerId(), r.getProductId(), r.getSerialNo(), r.getServiceType(), r.getDescription(), r.getUrgency(), r.getContactName(), r.getContactPhone());
    }

    public int update(ServiceRequest r) throws SQLException {
        String sql = "UPDATE service_request SET customer_id=?, product_id=?, serial_no=?, service_type=?, description=?, urgency=?, status=?, engineer_id=?, contact_name=?, contact_phone=?, assigned_at=?, closed_at=? WHERE id=?";
        return update(sql, r.getCustomerId(), r.getProductId(), r.getSerialNo(), r.getServiceType(), r.getDescription(), r.getUrgency(), r.getStatus(), r.getEngineerId(), r.getContactName(), r.getContactPhone(), r.getAssignedAt(), r.getClosedAt(), r.getId());
    }

    public int updateStatus(Long id, String status) throws SQLException {
        return update("UPDATE service_request SET status=? WHERE id=?", status, id);
    }

    public int assignEngineer(Long id, Long engineerId) throws SQLException {
        String sql = "UPDATE service_request SET engineer_id=?, status='ASSIGNED', assigned_at=NOW() WHERE id=?";
        return update(sql, engineerId, id);
    }

    public int close(Long id) throws SQLException {
        String sql = "UPDATE service_request SET status='CLOSED', closed_at=NOW() WHERE id=?";
        return update(sql, id);
    }

    public int deleteById(Long id) throws SQLException {
        return delete("DELETE FROM service_request WHERE id=?", id);
    }

    public ServiceRequest findById(Long id) throws SQLException {
        return queryOne("SELECT * FROM service_request WHERE id=?", ServiceRequest.class, id);
    }

    public ServiceRequest findByRequestNo(String requestNo) throws SQLException {
        return queryOne("SELECT * FROM service_request WHERE request_no=?", ServiceRequest.class, requestNo);
    }

    public List<ServiceRequest> findAll() throws SQLException {
        return queryList("SELECT * FROM service_request ORDER BY id DESC", ServiceRequest.class);
    }

    public List<ServiceRequest> findByStatus(String status) throws SQLException {
        return queryList("SELECT * FROM service_request WHERE status=? ORDER BY id DESC", ServiceRequest.class, status);
    }

    public List<ServiceRequest> findByCustomerId(Long customerId) throws SQLException {
        return queryList("SELECT * FROM service_request WHERE customer_id=? ORDER BY id DESC", ServiceRequest.class, customerId);
    }

    public List<ServiceRequest> findByEngineerId(Long engineerId) throws SQLException {
        return queryList("SELECT * FROM service_request WHERE engineer_id=? ORDER BY id DESC", ServiceRequest.class, engineerId);
    }

    public List<ServiceRequest> findPending() throws SQLException {
        return queryList("SELECT * FROM service_request WHERE status='PENDING' ORDER BY id DESC", ServiceRequest.class);
    }

    public Long countByStatus(String status) throws SQLException {
        return queryScalar("SELECT COUNT(*) FROM service_request WHERE status=?", status);
    }
}