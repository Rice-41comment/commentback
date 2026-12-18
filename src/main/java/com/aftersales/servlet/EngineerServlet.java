package com.aftersales.servlet;

import com.aftersales.bean.Engineer;
import com.aftersales.service.EngineerService;
import com.aftersales.util.ResponseUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/api/engineer/*")
public class EngineerServlet extends BaseServlet {

    private final EngineerService service = new EngineerService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            String action = req.getParameter("action");
            if ("idle".equals(action)) {
                ResponseUtil.success(resp, service.listIdle());
            } else if ("recommend".equals(action)) {
                String region = req.getParameter("region");
                String skill = req.getParameter("skill");
                ResponseUtil.success(resp, service.recommend(region, skill));
            } else if (req.getParameter("status") != null) {
                ResponseUtil.success(resp, service.listByStatus(req.getParameter("status")));
            } else {
                ResponseUtil.success(resp, service.listAll());
            }
            return;
        }
        Long id = parseId(pathInfo.split("/")[1]);
        if (id != null) {
            Engineer e = service.getById(id);
            if (e == null) {
                ResponseUtil.error(resp, 404, "工程师不存在");
            } else {
                ResponseUtil.success(resp, e);
            }
            return;
        }
        ResponseUtil.error(resp, 400, "请求格式错误");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        Engineer e = readJson(req, Engineer.class);

        if (pathInfo == null || pathInfo.equals("/")) {
            service.save(e);
            ResponseUtil.success(resp, "创建成功", null);
            return;
        }

        String[] parts = pathInfo.split("/");
        if (parts.length == 3 && "update".equals(parts[1])) {
            Long id = parseId(parts[2]);
            if (id != null) {
                e.setId(id);
                service.update(e);
                ResponseUtil.success(resp, "更新成功", null);
                return;
            }
        }
        if (parts.length == 4 && "status".equals(parts[1])) {
            Long id = parseId(parts[2]);
            if (id != null) {
                service.updateStatus(id, parts[3]);
                ResponseUtil.success(resp, "状态更新成功", null);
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