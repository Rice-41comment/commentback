package com.aftersales.dao;

import com.aftersales.bean.Engineer;

import java.sql.SQLException;
import java.util.List;

public class EngineerDAO extends BaseDAO<Engineer> {

    public int insert(Engineer e) throws SQLException {
        String sql = "INSERT INTO engineer(name, phone, region, skills, status, workload) VALUES(?,?,?,?,?,?)";
        return insert(sql, e.getName(), e.getPhone(), e.getRegion(), e.getSkills(), e.getStatus(), e.getWorkload());
    }

    public int update(Engineer e) throws SQLException {
        String sql = "UPDATE engineer SET name=?, phone=?, region=?, skills=?, status=?, workload=? WHERE id=?";
        return update(sql, e.getName(), e.getPhone(), e.getRegion(), e.getSkills(), e.getStatus(), e.getWorkload(), e.getId());
    }

    public int deleteById(Long id) throws SQLException {
        return delete("DELETE FROM engineer WHERE id=?", id);
    }

    public Engineer findById(Long id) throws SQLException {
        return queryOne("SELECT * FROM engineer WHERE id=?", Engineer.class, id);
    }

    public List<Engineer> findAll() throws SQLException {
        return queryList("SELECT * FROM engineer ORDER BY id DESC", Engineer.class);
    }

    public List<Engineer> findByStatus(String status) throws SQLException {
        return queryList("SELECT * FROM engineer WHERE status=? ORDER BY workload ASC", Engineer.class, status);
    }

    public List<Engineer> findIdle() throws SQLException {
        return queryList("SELECT * FROM engineer WHERE status='IDLE' ORDER BY workload ASC", Engineer.class);
    }

    public List<Engineer> findByRegionAndSkill(String region, String skill) throws SQLException {
        String sql = "SELECT * FROM engineer WHERE region LIKE ? AND (skills LIKE ? OR skills LIKE ?) AND status<>'OFF' ORDER BY workload ASC";
        String likeRegion = "%" + (region == null ? "" : region) + "%";
        String likeSkill1 = "%" + skill + "%";
        String likeSkill2 = skill;
        return queryList(sql, Engineer.class, likeRegion, likeSkill1, likeSkill2);
    }
}