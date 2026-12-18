package com.aftersales.servlet;

import com.aftersales.bean.KnowledgeArticle;
import com.aftersales.service.KnowledgeService;
import com.aftersales.util.ResponseUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/api/knowledge/*")
public class KnowledgeServlet extends BaseServlet {

    private final KnowledgeService service = new KnowledgeService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            String keyword = req.getParameter("keyword");
            String category = req.getParameter("category");

            if (keyword != null && !keyword.isEmpty()) {
                ResponseUtil.success(resp, service.search(keyword));
            } else if (category != null && !category.isEmpty()) {
                ResponseUtil.success(resp, service.listByCategory(category));
            } else if ("true".equals(req.getParameter("all"))) {
                ResponseUtil.success(resp, service.listAll());
            } else {
                ResponseUtil.success(resp, service.listPublished());
            }
            return;
        }
        Long id = parseId(pathInfo.split("/")[1]);
        if (id != null) {
            KnowledgeArticle k = service.getById(id);
            if (k == null) {
                ResponseUtil.error(resp, 404, "文章不存在");
            } else {
                ResponseUtil.success(resp, k);
            }
            return;
        }
        ResponseUtil.error(resp, 400, "请求格式错误");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/")) {
            KnowledgeArticle k = readJson(req, KnowledgeArticle.class);
            service.save(k);
            ResponseUtil.success(resp, "创建成功", null);
            return;
        }

        String[] parts = pathInfo.split("/");
        if (parts.length == 3 && parts[1].matches("\\d+") && "favorite".equals(parts[2])) {
            service.favorite(Long.valueOf(parts[1]));
            ResponseUtil.success(resp, "收藏成功", null);
            return;
        }
        if (parts.length == 3 && "update".equals(parts[1])) {
            Long id = parseId(parts[2]);
            if (id != null) {
                KnowledgeArticle k = readJson(req, KnowledgeArticle.class);
                k.setId(id);
                service.update(k);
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