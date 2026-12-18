package com.aftersales.service;

import com.aftersales.bean.KnowledgeArticle;
import com.aftersales.common.ServiceException;
import com.aftersales.dao.KnowledgeDAO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;

public class KnowledgeService {

    private static final Logger log = LoggerFactory.getLogger(KnowledgeService.class);
    private final KnowledgeDAO dao = new KnowledgeDAO();

    public KnowledgeArticle getById(Long id) {
        try {
            return dao.findById(id);
        } catch (SQLException e) {
            log.error("查询知识文章失败 id={}", id, e);
            throw new ServiceException("查询知识文章失败");
        }
    }

    public List<KnowledgeArticle> listAll() {
        try {
            return dao.findAll();
        } catch (SQLException e) {
            log.error("查询知识文章列表失败", e);
            throw new ServiceException("查询知识文章列表失败");
        }
    }

    public List<KnowledgeArticle> listPublished() {
        try {
            return dao.findPublished();
        } catch (SQLException e) {
            log.error("查询已发布知识文章失败", e);
            throw new ServiceException("查询知识文章失败");
        }
    }

    public List<KnowledgeArticle> listByCategory(String category) {
        try {
            return dao.findByCategory(category);
        } catch (SQLException e) {
            log.error("按分类查询知识文章失败 category={}", category, e);
            throw new ServiceException("查询知识文章失败");
        }
    }

    public List<KnowledgeArticle> search(String keyword) {
        try {
            if (keyword == null || keyword.trim().isEmpty()) {
                return dao.findPublished();
            }
            return dao.findByKeyword(keyword.trim());
        } catch (SQLException e) {
            log.error("搜索知识文章失败 keyword={}", keyword, e);
            throw new ServiceException("搜索知识文章失败");
        }
    }

    public boolean save(KnowledgeArticle k) {
        try {
            if (k.getStatus() == null) k.setStatus("PUBLISHED");
            if (k.getType() == null) k.setType("SOLUTION");
            if (k.getFavoriteCount() == null) k.setFavoriteCount(0);
            if (k.getTitle() == null || k.getTitle().trim().isEmpty()) {
                throw new ServiceException(400, "文章标题不能为空");
            }
            boolean ok = dao.insert(k) > 0;
            log.info("创建知识文章: title={}, result={}", k.getTitle(), ok);
            return ok;
        } catch (ServiceException e) {
            throw e;
        } catch (SQLException e) {
            log.error("创建知识文章失败", e);
            throw new ServiceException("创建知识文章失败");
        }
    }

    public boolean update(KnowledgeArticle k) {
        try {
            boolean ok = dao.update(k) > 0;
            log.info("更新知识文章 id={}, result={}", k.getId(), ok);
            return ok;
        } catch (SQLException e) {
            log.error("更新知识文章失败 id={}", k.getId(), e);
            throw new ServiceException("更新知识文章失败");
        }
    }

    public boolean favorite(Long id) {
        try {
            boolean ok = dao.incrementFavorite(id) > 0;
            if (!ok) throw new ServiceException(404, "文章不存在");
            log.info("收藏知识文章 id={}", id);
            return true;
        } catch (ServiceException e) {
            throw e;
        } catch (SQLException e) {
            log.error("收藏知识文章失败 id={}", id, e);
            throw new ServiceException("收藏失败");
        }
    }

    public boolean delete(Long id) {
        try {
            boolean ok = dao.deleteById(id) > 0;
            log.info("删除知识文章 id={}, result={}", id, ok);
            return ok;
        } catch (SQLException e) {
            log.error("删除知识文章失败 id={}", id, e);
            throw new ServiceException("删除知识文章失败");
        }
    }
}