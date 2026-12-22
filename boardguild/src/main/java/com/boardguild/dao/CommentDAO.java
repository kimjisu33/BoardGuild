package com.boardguild.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.boardguild.util.DBUtil;

public class CommentDAO {

	public static class CommentItem {
		private long id;
		private long postId;
		private long userId;
		private String authorName;
		private String content;
		private LocalDateTime createdAt;

		public long getId() { return id; }
		public void setId(long id) { this.id = id; }
		public long getPostId() { return postId; }
		public void setPostId(long postId) { this.postId = postId; }
		public long getUserId() { return userId; }
		public void setUserId(long userId) { this.userId = userId; }
		public String getAuthorName() { return authorName; }
		public void setAuthorName(String authorName) { this.authorName = authorName; }
		public String getContent() { return content; }
		public void setContent(String content) { this.content = content; }
		public LocalDateTime getCreatedAt() { return createdAt; }
		public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
	}

	public void insertComment(long postId, long userId, String content) throws SQLException, ClassNotFoundException {
		String sql = "INSERT INTO post_comments (post_id, user_id, content, created_at) VALUES (?, ?, ?, NOW())";
		Connection conn = null;
		PreparedStatement ps = null;
		try {
			conn = DBUtil.getConnection();
			ps = conn.prepareStatement(sql);
			ps.setLong(1, postId);
			ps.setLong(2, userId);
			ps.setString(3, content);
			ps.executeUpdate();
		} finally {
			DBUtil.close(null, ps, conn);
		}
	}

	public List<CommentItem> findByPostId(long postId) {
		String sql =
			"SELECT c.id, c.post_id, c.user_id, c.content, c.created_at, u.name AS author_name " +
			"FROM post_comments c " +
			"JOIN users u ON u.id = c.user_id " +
			"WHERE c.post_id = ? " +
			"ORDER BY c.id ASC";

		List<CommentItem> list = new ArrayList<>();
		Connection conn = null;
		PreparedStatement ps = null;
		ResultSet rs = null;
		try {
			conn = DBUtil.getConnection();
			ps = conn.prepareStatement(sql);
			ps.setLong(1, postId);
			rs = ps.executeQuery();
			while (rs.next()) {
				CommentItem item = new CommentItem();
				item.setId(rs.getLong("id"));
				item.setPostId(rs.getLong("post_id"));
				item.setUserId(rs.getLong("user_id"));
				item.setAuthorName(rs.getString("author_name"));
				item.setContent(rs.getString("content"));
				item.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
				list.add(item);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(rs, ps, conn);
		}
		return list;
	}
	
	public boolean deleteComment(long commentId, long userId) throws SQLException, ClassNotFoundException {
		String sql = "DELETE FROM post_comments WHERE id = ? AND user_id = ?";
		Connection conn = null;
		PreparedStatement ps = null;
		try {
			conn = DBUtil.getConnection();
			ps = conn.prepareStatement(sql);
			ps.setLong(1, commentId);
			ps.setLong(2, userId);
			return ps.executeUpdate() > 0;
		} finally {
			DBUtil.close(null, ps, conn);
		}
	}
}