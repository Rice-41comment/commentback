package com.aftersales.servlet;

import com.aftersales.util.JsonUtil;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;

public abstract class BaseServlet extends HttpServlet {

    protected String readBody(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }

    protected <T> T readJson(HttpServletRequest req, Class<T> clazz) throws IOException {
        return JsonUtil.fromJson(readBody(req), clazz);
    }

    protected Long parseId(String str) {
        if (str == null || !str.matches("\\d+")) return null;
        return Long.valueOf(str);
    }
}