package com.aftersales.servlet;

import com.aftersales.bean.Product;
import com.aftersales.service.ProductService;
import com.aftersales.util.ResponseUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/api/product/*")
public class ProductServlet extends BaseServlet {

    private final ProductService service = new ProductService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            String customerId = req.getParameter("customerId");
            String serialNo = req.getParameter("serialNo");
            String keyword = req.getParameter("keyword");

            if (serialNo != null && !serialNo.isEmpty()) {
                Product p = service.getBySerialNo(serialNo);
                if (p == null) {
                    ResponseUtil.error(resp, 404, "产品不存在");
                } else {
                    ResponseUtil.success(resp, p);
                }
            } else if (customerId != null && !customerId.isEmpty()) {
                ResponseUtil.success(resp, service.listByCustomerId(Long.valueOf(customerId)));
            } else if (keyword != null && !keyword.isEmpty()) {
                ResponseUtil.success(resp, service.search(keyword));
            } else {
                ResponseUtil.success(resp, service.listAll());
            }
            return;
        }
        Long id = parseId(pathInfo.split("/")[1]);
        if (id != null) {
            Product p = service.getById(id);
            if (p == null) {
                ResponseUtil.error(resp, 404, "产品不存在");
            } else {
                ResponseUtil.success(resp, p);
            }
            return;
        }
        ResponseUtil.error(resp, 400, "请求格式错误");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        Product p = readJson(req, Product.class);

        if (pathInfo == null || pathInfo.equals("/")) {
            service.save(p);
            ResponseUtil.success(resp, "创建成功", null);
            return;
        }
        String[] parts = pathInfo.split("/");
        if (parts.length == 3 && "update".equals(parts[1])) {
            Long id = parseId(parts[2]);
            if (id != null) {
                p.setId(id);
                service.update(p);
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