package com.aftersales.servlet;

import com.aftersales.bean.Customer;
import com.aftersales.service.CustomerService;
import com.aftersales.util.ResponseUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/api/customer/*")
public class CustomerServlet extends BaseServlet {

    private final CustomerService service = new CustomerService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            String keyword = req.getParameter("keyword");
            ResponseUtil.success(resp, service.search(keyword));
            return;
        }
        Long id = parseId(pathInfo.split("/")[1]);
        if (id != null) {
            Customer c = service.getById(id);
            if (c == null) {
                ResponseUtil.error(resp, 404, "客户不存在");
            } else {
                ResponseUtil.success(resp, c);
            }
            return;
        }
        ResponseUtil.error(resp, 400, "请求格式错误");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        Customer c = readJson(req, Customer.class);

        if (pathInfo == null || pathInfo.equals("/")) {
            service.save(c);
            ResponseUtil.success(resp, "创建成功", null);
            return;
        }

        String[] parts = pathInfo.split("/");
        if (parts.length == 3 && "update".equals(parts[1])) {
            Long id = parseId(parts[2]);
            if (id != null) {
                c.setId(id);
                service.update(c);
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