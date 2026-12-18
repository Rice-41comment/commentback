package com.aftersales.servlet;

import com.aftersales.bean.ServiceRequest;
import com.aftersales.service.ServiceRequestService;
import com.aftersales.util.JsonUtil;
import com.aftersales.util.ResponseUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/api/request/*")
public class ServiceRequestServlet extends BaseServlet {

    private final ServiceRequestService service = new ServiceRequestService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            String summary = req.getParameter("summary");

            if ("true".equals(summary)) {
                Map<String, Long> map = new HashMap<>();
                for (String s : new String[]{"PENDING", "ASSIGNED", "PROCESSING", "COMPLETED", "CLOSED", "REJECTED", "CANCELLED"}) {
                    map.put(s, service.countByStatus(s));
                }
                ResponseUtil.success(resp, map);
            } else if (req.getParameter("status") != null) {
                ResponseUtil.success(resp, service.listByStatus(req.getParameter("status")));
            } else if ("pending".equals(req.getParameter("action"))) {
                ResponseUtil.success(resp, service.listPending());
            } else if (req.getParameter("customerId") != null) {
                ResponseUtil.success(resp, service.listByCustomerId(Long.valueOf(req.getParameter("customerId"))));
            } else if (req.getParameter("engineerId") != null) {
                ResponseUtil.success(resp, service.listByEngineerId(Long.valueOf(req.getParameter("engineerId"))));
            } else {
                ResponseUtil.success(resp, service.listAll());
            }
            return;
        }
        Long id = parseId(pathInfo.split("/")[1]);
        if (id != null) {
            ServiceRequest r = service.getById(id);
            if (r == null) {
                ResponseUtil.error(resp, 404, "请求不存在");
            } else {
                ResponseUtil.success(resp, r);
            }
            return;
        }
        ResponseUtil.error(resp, 400, "请求格式错误");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/")) {
            ServiceRequest r = readJson(req, ServiceRequest.class);
            service.save(r);
            ResponseUtil.success(resp, "创建成功", null);
            return;
        }

        String[] parts = pathInfo.split("/");
        if (parts.length == 3 && parts[1].matches("\\d+") && "assign".equals(parts[2])) {
            @SuppressWarnings("unchecked")
            Map<String, Object> map = JsonUtil.fromJson(readBody(req), Map.class);
            Long engineerId = ((Number) map.get("engineerId")).longValue();
            service.assign(Long.valueOf(parts[1]), engineerId);
            ResponseUtil.success(resp, "指派成功", null);
            return;
        }

        if (parts.length == 3 && parts[1].matches("\\d+") && "status".equals(parts[2])) {
            @SuppressWarnings("unchecked")
            Map<String, Object> map = JsonUtil.fromJson(readBody(req), Map.class);
            String status = (String) map.get("status");
            service.updateStatus(Long.valueOf(parts[1]), status);
            ResponseUtil.success(resp, "状态更新成功", null);
            return;
        }

        if (parts.length == 3 && parts[1].matches("\\d+") && "close".equals(parts[2])) {
            service.close(Long.valueOf(parts[1]));
            ResponseUtil.success(resp, "已关闭", null);
            return;
        }

        if (parts.length == 3 && "update".equals(parts[1])) {
            Long id = parseId(parts[2]);
            if (id != null) {
                ServiceRequest r = readJson(req, ServiceRequest.class);
                r.setId(id);
                service.update(r);
                ResponseUtil.success(resp, "更新成功", null);
                return;
            }
        }

        if (parts.length == 3 && "delete".equals(parts[1])) {
            Long id = parseId(parts[2]);
            if (id != null) {
                service.delete(id);
                ResponseUtil.success(resp, "删除成功", null);
                return;
            }
        }

        ResponseUtil.error(resp, 400, "请求格式错误");
    }
}