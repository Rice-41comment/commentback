package com.aftersales.dao;

import com.aftersales.bean.KnowledgeArticle;

import java.sql.SQLException;
import java.util.List;

public class KnowledgeDAO extends BaseDAO<KnowledgeArticle> {

    public int insert(KnowledgeArticle k) throws SQLException {
        String sql = "INSERT INTO knowledge_article(title, type, category, content, tags, request_id, author_id, favorite_count, status) VALUES(?,?,?,?,?,?,?,?,?)";
        return insert(sql, k.getTitle(), k.getType(), k.getCategory(), k.getContent(), k.getTags(), k.getRequestId(), k.getAuthorId(), k.getFavoriteCount(), k.getStatus());
    }

    public int update(KnowledgeArticle k) throws SQLException {
        String sql = "UPDATE knowledge_article SET title=?, type=?, category=?, content=?, tags=?, request_id=?, author_id=?, favorite_count=?, status=? WHERE id=?";
        return update(sql, k.getTitle(), k.getType(), k.getCategory(), k.getContent(), k.getTags(), k.getRequestId(), k.getAuthorId(), k.getFavoriteCount(), k.getStatus(), k.getId());
    }

    public int deleteById(Long id) throws SQLException {
        return delete("DELETE FROM knowledge_article WHERE id=?", id);
    }

    public KnowledgeArticle findById(Long id) throws SQLException {
        return queryOne("SELECT * FROM knowledge_article WHERE id=?", KnowledgeArticle.class, id);
    }

    public List<KnowledgeArticle> findAll() throws SQLException {
        return queryList("SELECT * FROM knowledge_article ORDER BY id DESC", KnowledgeArticle.class);
    }

    public List<KnowledgeArticle> findPublished() throws SQLException {
        return queryList("SELECT * FROM knowledge_article WHERE status='PUBLISHED' ORDER BY id DESC", KnowledgeArticle.class);
    }

    public List<KnowledgeArticle> findByCategory(String category) throws SQLException {
        return queryList("SELECT * FROM knowledge_article WHERE category=? AND status='PUBLISHED' ORDER BY id DESC", KnowledgeArticle.class, category);
    }

    public List<KnowledgeArticle> findByKeyword(String keyword) throws SQLException {
        String like = "%" + keyword + "%";
        String sql = "SELECT * FROM knowledge_article WHERE status='PUBLISHED' AND (title LIKE ? OR content LIKE ? OR tags LIKE ?) ORDER BY id DESC";
        return queryList(sql, KnowledgeArticle.class, like, like, like);
    }

    public int incrementFavorite(Long id) throws SQLException {
        return update("UPDATE knowledge_article SET favorite_count = favorite_count + 1 WHERE id=?", id);
    }
}