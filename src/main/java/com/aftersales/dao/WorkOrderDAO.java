package com.aftersales.dao;

import com.aftersales.bean.WorkOrder;

import java.sql.SQLException;
import java.util.List;

public class WorkOrderDAO extends BaseDAO<WorkOrder> {

    public int insert(WorkOrder wo) throws SQLException {
        String sql = "INSERT INTO work_order(order_no, request_id, engineer_id, service_type, plan_visit_at, status, remark) VALUES(?,?,?,?,?,?,?)";
        return insert(sql, wo.getOrderNo(), wo.getRequestId(), wo.getEngineerId(), wo.getServiceType(), wo.getPlanVisitAt(), wo.getStatus(), wo.getRemark());
    }

    public int update(WorkOrder wo) throws SQLException {
        String sql = "UPDATE work_order SET engineer_id=?, plan_visit_at=?, started_at=?, completed_at=?, total_cost=?, status=?, solution=?, remark=? WHERE id=?";
        return update(sql, wo.getEngineerId(), wo.getPlanVisitAt(), wo.getStartedAt(), wo.getCompletedAt(), wo.getTotalCost(), wo.getStatus(), wo.getSolution(), wo.getRemark(), wo.getId());
    }

    public int updateStatus(Long id, String status) throws SQLException {
        return update("UPDATE work_order SET status=? WHERE id=?", status, id);
    }

    public int startWork(Long id) throws SQLException {
        return update("UPDATE work_order SET status='IN_PROGRESS', started_at=NOW() WHERE id=?", id);
    }

    public int completeWork(Long id) throws SQLException {
        return update("UPDATE work_order SET status='COMPLETED', completed_at=NOW() WHERE id=?", id);
    }

    public int deleteById(Long id) throws SQLException {
        return delete("DELETE FROM work_order WHERE id=?", id);
    }

    public WorkOrder findById(Long id) throws SQLException {
        return queryOne("SELECT * FROM work_order WHERE id=?", WorkOrder.class, id);
    }

    public WorkOrder findByOrderNo(String orderNo) throws SQLException {
        return queryOne("SELECT * FROM work_order WHERE order_no=?", WorkOrder.class, orderNo);
    }

    public WorkOrder findByRequestId(Long requestId) throws SQLException {
        return queryOne("SELECT * FROM work_order WHERE request_id=?", WorkOrder.class, requestId);
    }

    public List<WorkOrder> findAll() throws SQLException {
        return queryList("SELECT * FROM work_order ORDER BY id DESC", WorkOrder.class);
    }

    public List<WorkOrder> findByEngineerId(Long engineerId) throws SQLException {
        return queryList("SELECT * FROM work_order WHERE engineer_id=? ORDER BY id DESC", WorkOrder.class, engineerId);
    }

    public List<WorkOrder> findByStatus(String status) throws SQLException {
        return queryList("SELECT * FROM work_order WHERE status=? ORDER BY id DESC", WorkOrder.class, status);
    }
}