package com.aftersales.dao;

import com.aftersales.util.DBUtil;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import org.apache.commons.dbutils.handlers.ScalarHandler;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class BaseDAO<T> {

    protected final QueryRunner runner = new QueryRunner();

    private Connection getConn() throws SQLException {
        return DBUtil.getConnection();
    }

    public int insert(String sql, Object... params) throws SQLException {
        Connection conn = getConn();
        if (DBUtil.hasTransaction()) {
            return runner.update(conn, sql, params);
        }
        try {
            return runner.update(conn, sql, params);
        } finally {
            conn.close();
        }
    }

    public int update(String sql, Object... params) throws SQLException {
        Connection conn = getConn();
        if (DBUtil.hasTransaction()) {
            return runner.update(conn, sql, params);
        }
        try {
            return runner.update(conn, sql, params);
        } finally {
            conn.close();
        }
    }

    public int delete(String sql, Object... params) throws SQLException {
        Connection conn = getConn();
        if (DBUtil.hasTransaction()) {
            return runner.update(conn, sql, params);
        }
        try {
            return runner.update(conn, sql, params);
        } finally {
            conn.close();
        }
    }

    public T queryOne(String sql, Class<T> clazz, Object... params) throws SQLException {
        Connection conn = getConn();
        if (DBUtil.hasTransaction()) {
            return runner.query(conn, sql, new BeanHandler<>(clazz), params);
        }
        try {
            return runner.query(conn, sql, new BeanHandler<>(clazz), params);
        } finally {
            conn.close();
        }
    }

    public List<T> queryList(String sql, Class<T> clazz, Object... params) throws SQLException {
        Connection conn = getConn();
        if (DBUtil.hasTransaction()) {
            return runner.query(conn, sql, new BeanListHandler<>(clazz), params);
        }
        try {
            return runner.query(conn, sql, new BeanListHandler<>(clazz), params);
        } finally {
            conn.close();
        }
    }

    public List<T> queryListPage(String sql, Class<T> clazz, long offset, int limit, Object... params) throws SQLException {
        StringBuilder sb = new StringBuilder(sql);
        sb.append(" LIMIT ? OFFSET ?");
        Object[] newParams = new Object[params.length + 2];
        System.arraycopy(params, 0, newParams, 0, params.length);
        newParams[params.length] = limit;
        newParams[params.length + 1] = offset;
        return queryList(sb.toString(), clazz, newParams);
    }

    public <R> R queryScalar(String sql, Object... params) throws SQLException {
        Connection conn = getConn();
        if (DBUtil.hasTransaction()) {
            return runner.query(conn, sql, new ScalarHandler<>(), params);
        }
        try {
            return runner.query(conn, sql, new ScalarHandler<>(), params);
        } finally {
            conn.close();
        }
    }
}