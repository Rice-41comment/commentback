package com.aftersales.util;

import com.aftersales.common.ApiResponse;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

public class ResponseUtil {

    public static void writeJson(HttpServletResponse resp, ApiResponse<?> apiResponse) {
        resp.setContentType("application/json;charset=UTF-8");
        try (PrintWriter out = resp.getWriter()) {
            out.write(JsonUtil.toJson(apiResponse));
            out.flush();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void success(HttpServletResponse resp, Object data) {
        writeJson(resp, ApiResponse.success(data));
    }

    public static void success(HttpServletResponse resp, String message, Object data) {
        writeJson(resp, ApiResponse.success(message, data));
    }

    public static void error(HttpServletResponse resp, int code, String message) {
        writeJson(resp, ApiResponse.error(code, message));
    }

    public static void error(HttpServletResponse resp, String message) {
        writeJson(resp, ApiResponse.error(message));
    }
}