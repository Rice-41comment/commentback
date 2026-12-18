package com.aftersales.servlet;

import com.aftersales.bean.WorkOrder;
import com.aftersales.service.WorkOrderService;
import com.aftersales.util.ResponseUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/api/order/*")
public class WorkOrderServlet extends BaseServlet {

    private final WorkOrderService service = new WorkOrderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            String requestId = req.getParameter("requestId");

            if (requestId != null && !requestId.isEmpty()) {
                WorkOrder wo = service.getByRequestId(Long.valueOf(requestId));
                if (wo == null) {
                    ResponseUtil.error(resp, 404, "工单不存在");
                } else {
                    ResponseUtil.success(resp, wo);
                }
            } else if (req.getParameter("engineerId") != null) {
                ResponseUtil.success(resp, service.listByEngineerId(Long.valueOf(req.getParameter("engineerId"))));
            } else if (req.getParameter("status") != null) {
                ResponseUtil.success(resp, service.listByStatus(req.getParameter("status")));
            } else {
                ResponseUtil.success(resp, service.listAll());
            }
            return;
        }
        Long id = parseId(pathInfo.split("/")[1]);
        if (id != null) {
            WorkOrder wo = service.getById(id);
            if (wo == null) {
                ResponseUtil.error(resp, 404, "工单不存在");
            } else {
                ResponseUtil.success(resp, wo);
            }
            return;
        }
        ResponseUtil.error(resp, 400, "请求格式错误");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/")) {
            WorkOrder wo = readJson(req, WorkOrder.class);
            service.save(wo);
            ResponseUtil.success(resp, "创建成功", null);
            return;
        }

        String[] parts = pathInfo.split("/");
        if (parts.length == 3 && parts[1].matches("\\d+") && "start".equals(parts[2])) {
            service.startWork(Long.valueOf(parts[1]));
            ResponseUtil.success(resp, "已开始服务", null);
            return;
        }
        if (parts.length == 3 && parts[1].matches("\\d+") && "complete".equals(parts[2])) {
            service.completeWork(Long.valueOf(parts[1]));
            ResponseUtil.success(resp, "已完成服务", null);
            return;
        }
        if (parts.length == 3 && "update".equals(parts[1])) {
            Long id = parseId(parts[2]);
            if (id != null) {
                WorkOrder wo = readJson(req, WorkOrder.class);
                wo.setId(id);
                service.update(wo);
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