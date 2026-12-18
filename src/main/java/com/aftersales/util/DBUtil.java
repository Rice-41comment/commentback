package com.aftersales.util;

import com.alibaba.druid.pool.DruidDataSourceFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public class DBUtil {

    private static final Logger log = LoggerFactory.getLogger(DBUtil.class);
    private static DataSource dataSource;
    private static final ThreadLocal<Connection> TL = new ThreadLocal<>();

    static {
        try {
            Properties props = new Properties();
            InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties");
            if (in == null) {
                throw new RuntimeException("db.properties not found in classpath");
            }
            props.load(in);
            dataSource = DruidDataSourceFactory.createDataSource(props);
            log.info("Druid DataSource initialized successfully");
        } catch (Exception e) {
            log.error("Failed to initialize DataSource", e);
            throw new RuntimeException("Failed to initialize DataSource", e);
        }
    }

    public static DataSource getDataSource() {
        return dataSource;
    }

    public static Connection getConnection() throws SQLException {
        Connection conn = TL.get();
        if (conn != null) return conn;
        return dataSource.getConnection();
    }

    public static void beginTransaction() throws SQLException {
        Connection conn = dataSource.getConnection();
        conn.setAutoCommit(false);
        TL.set(conn);
    }

    public static void commit() throws SQLException {
        Connection conn = TL.get();
        if (conn != null) {
            conn.commit();
            close();
        }
    }

    public static void rollback() {
        Connection conn = TL.get();
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException e) {
                log.error("rollback failed", e);
            } finally {
                close();
            }
        }
    }

    private static void close() {
        Connection conn = TL.get();
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                log.error("close connection failed", e);
            }
            TL.remove();
        }
    }

    public static boolean hasTransaction() {
        return TL.get() != null;
    }
}