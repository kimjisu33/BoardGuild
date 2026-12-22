package com.boardguild.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.boardguild.dto.RecruitPostDTO;
import com.boardguild.util.DBUtil;

public class PostDAO {

	private static final Set<String> ALLOWED_KEYWORDS =
			Set.of("추리", "퍼즐", "전략", "파티게임");

	public long createPost(long authorId, Long groupId, String postType, String title,
			String content, int recruitSlots, String[] keywords) throws Exception {
		String insertPost =
			"INSERT INTO recruit_posts (author_id, group_id, post_type, title, content, recruit_slots, status) " +
			"VALUES (?, ?, ?, ?, ?, ?, 'OPEN')";
		String selectKeywordId = "SELECT id FROM keywords WHERE name = ?";
		String linkKeyword = "INSERT IGNORE INTO post_keywords (post_id, keyword_id) VALUES (?, ?)";

		Connection conn = null;
		try {
			conn = DBUtil.getConnection();
			conn.setAutoCommit(false);

			long postId;
			try (PreparedStatement ps = conn.prepareStatement(insertPost, Statement.RETURN_GENERATED_KEYS)) {
				ps.setLong(1, authorId);
				if (groupId == null) {
					ps.setNull(2, Types.BIGINT);
				} else {
					ps.setLong(2, groupId);
				}
				ps.setString(3, postType);
				ps.setString(4, title);
				ps.setString(5, content);
				ps.setInt(6, recruitSlots);
				ps.executeUpdate();

				try (ResultSet keys = ps.getGeneratedKeys()) {
					if (!keys.next()) {
						throw new SQLException("게시글 ID 생성 실패");
					}
					postId = keys.getLong(1);
				}
			}

			if (keywords != null) {
				Set<String> uniqueKeywords = new LinkedHashSet<>();
				for (String raw : keywords) {
					if (raw == null) continue;
					String kw = raw.trim();
					if (ALLOWED_KEYWORDS.contains(kw)) {
						uniqueKeywords.add(kw);
					}
				}

				for (String kw : uniqueKeywords) {
					long kwId;
					try (PreparedStatement ps = conn.prepareStatement(selectKeywordId)) {
						ps.setString(1, kw);
						try (ResultSet rs = ps.executeQuery()) {
							if (!rs.next()) continue;
							kwId = rs.getLong(1);
						}
					}

					try (PreparedStatement ps = conn.prepareStatement(linkKeyword)) {
						ps.setLong(1, postId);
						ps.setLong(2, kwId);
						ps.executeUpdate();
					}
				}
			}

			conn.commit();
			return postId;
		} catch (Exception e) {
			if (conn != null) {
				try {
					conn.rollback();
				} catch (SQLException ignored) {
				}
			}
			throw e;
		} finally {
			DBUtil.close(null, null, conn);
		}
	}


	public List<RecruitPostDTO> findRecruitPostsByGroupType(String groupType) {
		boolean hasType = "GUILD".equals(groupType) || "PARTY".equals(groupType);
		String targetPostType = "GUILD".equals(groupType) ? "GUILD_RECRUIT" : "PARTY_RECRUIT";

		String sql =
			"SELECT p.id, p.author_id, p.group_id, p.post_type, p.title, p.content, " +
			"       p.recruit_slots, p.status, p.created_at, " +
			"       u.name AS author_name, " +
			"       g.name AS group_name, " +
			"       CASE WHEN p.group_id IS NULL THEN 0 ELSE (" +
			"           SELECT COUNT(*) FROM group_members gm " +
			"           WHERE gm.group_id = p.group_id AND gm.status = 'APPROVED'" +
			"       ) END AS approved_count, " +
			"       GROUP_CONCAT(DISTINCT k.name ORDER BY k.id SEPARATOR ',') AS keywords_csv " +
			"FROM recruit_posts p " +
			"JOIN users u ON u.id = p.author_id " +
			"LEFT JOIN `groups` g ON g.id = p.group_id " +
			"LEFT JOIN post_keywords pk ON pk.post_id = p.id " +
			"LEFT JOIN keywords k ON k.id = pk.keyword_id " +
			(hasType ? "WHERE p.post_type = ? " : "") +
			"GROUP BY p.id, p.author_id, p.group_id, p.post_type, p.title, p.content, " +
			"         p.recruit_slots, p.status, p.created_at, u.name, g.name " +
			"ORDER BY CASE WHEN p.status = 'OPEN' THEN 0 ELSE 1 END, p.id DESC";

		List<RecruitPostDTO> posts = new ArrayList<>();
		Connection conn = null;
		PreparedStatement ps = null;
		ResultSet rs = null;

		try {
			conn = DBUtil.getConnection();
			ps = conn.prepareStatement(sql);
			if (hasType) {
				ps.setString(1, targetPostType);
			}

			rs = ps.executeQuery();
			while (rs.next()) {
				long id = rs.getLong("id");
				RecruitPostDTO post = new RecruitPostDTO();
				post.setId(id);
				post.setAuthorId(rs.getLong("author_id"));

				long groupId = rs.getLong("group_id");
				post.setGroupId(rs.wasNull() ? null : groupId);

				String postType = rs.getString("post_type");
				post.setPostType(postType);
				post.setTitle(rs.getString("title"));
				post.setContent(rs.getString("content"));
				post.setRecruitSlots(rs.getInt("recruit_slots"));
				post.setApprovedCount(rs.getInt("approved_count"));
				post.setStatus(rs.getString("status"));
				post.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
				post.setAuthorName(rs.getString("author_name"));
				post.setGroupName(rs.getString("group_name"));

				String kwCsv = rs.getString("keywords_csv");
				if (kwCsv != null && !kwCsv.isBlank()) {
					post.setKeywords(Arrays.asList(kwCsv.split(",")));
				} else {
					post.setKeywords(new ArrayList<>());
				}

				posts.add(post);
			}
		} catch (Exception e) {
			System.err.println("[PostDAO.findRecruitPostsByGroupType] groupType=" + groupType + " / " + e.getMessage());
			e.printStackTrace();
		} finally {
			DBUtil.close(rs, ps, conn);
		}

		return posts;
	}

	public RecruitPostDTO findPostById(long postId) {
		String sql =
			"SELECT p.id, p.author_id, p.group_id, p.post_type, p.title, p.content, " +
			"       p.recruit_slots, p.status, p.created_at, " +
			"       u.name AS author_name, " +
			"       g.name AS group_name, " +
			"       GROUP_CONCAT(DISTINCT k.name ORDER BY k.id SEPARATOR ',') AS keywords_csv " +
			"FROM recruit_posts p " +
			"JOIN users u ON u.id = p.author_id " +
			"LEFT JOIN `groups` g ON g.id = p.group_id " +
			"LEFT JOIN post_keywords pk ON pk.post_id = p.id " +
			"LEFT JOIN keywords k ON k.id = pk.keyword_id " +
			"WHERE p.id = ? " +
			"GROUP BY p.id, p.author_id, p.group_id, p.post_type, p.title, p.content, " +
			"         p.recruit_slots, p.status, p.created_at, u.name, g.name";

		Connection conn = null;
		PreparedStatement ps = null;
		ResultSet rs = null;

		try {
			conn = DBUtil.getConnection();
			ps = conn.prepareStatement(sql);
			ps.setLong(1, postId);

			rs = ps.executeQuery();
			if (!rs.next()) {
				return null;
			}

			RecruitPostDTO post = new RecruitPostDTO();
			post.setId(rs.getLong("id"));
			post.setAuthorId(rs.getLong("author_id"));

			long groupId = rs.getLong("group_id");
			post.setGroupId(rs.wasNull() ? null : groupId);

			post.setPostType(rs.getString("post_type"));
			post.setTitle(rs.getString("title"));
			post.setContent(rs.getString("content"));
			post.setRecruitSlots(rs.getInt("recruit_slots"));
			post.setStatus(rs.getString("status"));
			post.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
			post.setAuthorName(rs.getString("author_name"));
			post.setGroupName(rs.getString("group_name"));

			String kwCsv = rs.getString("keywords_csv");
			if (kwCsv != null && !kwCsv.isBlank()) {
				post.setKeywords(Arrays.asList(kwCsv.split(",")));
			} else {
				post.setKeywords(new ArrayList<>());
			}

			return post;
		} catch (Exception e) {
			System.err.println("[PostDAO.findPostById] postId=" + postId + " / " + e.getMessage());
			e.printStackTrace();
			return null;
		} finally {
			DBUtil.close(rs, ps, conn);
		}
	}
	
	public boolean deletePost(long postId, long authorId) throws SQLException {
		String deleteKeywordsSql =
			"DELETE pk FROM post_keywords pk " +
			"JOIN recruit_posts p ON p.id = pk.post_id " +
			"WHERE pk.post_id = ? AND p.author_id = ?";
		String deleteCommentsSql =
			"DELETE c FROM post_comments c " +
			"JOIN recruit_posts p ON p.id = c.post_id " +
			"WHERE c.post_id = ? AND p.author_id = ?";
		String deletePostSql = "DELETE FROM recruit_posts WHERE id = ? AND author_id = ?";

		Connection conn = null;
		try {
			conn = DBUtil.getConnection();
			conn.setAutoCommit(false);

			try (PreparedStatement ps = conn.prepareStatement(deleteKeywordsSql)) {
				ps.setLong(1, postId);
				ps.setLong(2, authorId);
				ps.executeUpdate();
			}

			try (PreparedStatement ps = conn.prepareStatement(deleteCommentsSql)) {
				ps.setLong(1, postId);
				ps.setLong(2, authorId);
				ps.executeUpdate();
			}

			int affected;
			try (PreparedStatement ps = conn.prepareStatement(deletePostSql)) {
				ps.setLong(1, postId);
				ps.setLong(2, authorId);
				affected = ps.executeUpdate();
			}

			if (affected == 0) {
				conn.rollback();
				return false;
			}

			conn.commit();
			return true;
		} catch (Exception e) {
			if (conn != null) {
				try {
					conn.rollback();
				} catch (SQLException ignored) {
				}
			}
			if (e instanceof SQLException se) {
				throw se;
			}
			throw new SQLException("게시글 삭제 중 오류 발생", e);
		} finally {
			if (conn != null) {
				try {
					conn.setAutoCommit(true);
				} catch (SQLException ignored) {
				}
			}
			DBUtil.close(conn);
		}
	}


	public List<RecruitPostDTO> searchRecruitPosts(String groupType, String query, String keyword) {
		boolean hasType = "GUILD".equals(groupType) || "PARTY".equals(groupType);
		String targetPostType = "GUILD".equals(groupType) ? "GUILD_RECRUIT" : "PARTY_RECRUIT";

		String trimmedQuery = (query == null) ? "" : query.trim();
		String trimmedKeyword = (keyword == null) ? "" : keyword.trim();
		boolean hasQuery = !trimmedQuery.isEmpty();
		boolean hasKeyword = ALLOWED_KEYWORDS.contains(trimmedKeyword);

		StringBuilder sql = new StringBuilder(
			"SELECT p.id, p.author_id, p.group_id, p.post_type, p.title, p.content, " +
			"       p.recruit_slots, p.status, p.created_at, " +
			"       u.name AS author_name, " +
			"       g.name AS group_name, " +
			"       CASE WHEN p.group_id IS NULL THEN 0 ELSE (" +
			"           SELECT COUNT(*) FROM group_members gm " +
			"           WHERE gm.group_id = p.group_id AND gm.status = 'APPROVED'" +
			"       ) END AS approved_count, " +
			"       GROUP_CONCAT(DISTINCT k.name ORDER BY k.id SEPARATOR ',') AS keywords_csv " +
			"FROM recruit_posts p " +
			"JOIN users u ON u.id = p.author_id " +
			"LEFT JOIN `groups` g ON g.id = p.group_id " +
			"LEFT JOIN post_keywords pk ON pk.post_id = p.id " +
			"LEFT JOIN keywords k ON k.id = pk.keyword_id "
		);

		List<String> conditions = new ArrayList<>();
		List<Object> params = new ArrayList<>();

		if (hasType) {
			conditions.add("p.post_type = ?");
			params.add(targetPostType);
		}
		if (hasQuery) {
			conditions.add("(p.title LIKE ? OR p.content LIKE ? OR g.name LIKE ? OR u.name LIKE ?)");
			String like = "%" + trimmedQuery + "%";
			params.add(like);
			params.add(like);
			params.add(like);
			params.add(like);
		}
		if (hasKeyword) {
			conditions.add("EXISTS (" +
				"SELECT 1 FROM post_keywords pk2 " +
				"JOIN keywords k2 ON k2.id = pk2.keyword_id " +
				"WHERE pk2.post_id = p.id AND k2.name = ?" +
				")");
			params.add(trimmedKeyword);
		}

		if (!conditions.isEmpty()) {
			sql.append("WHERE ").append(String.join(" AND ", conditions)).append(" ");
		}

		sql.append(
			"GROUP BY p.id, p.author_id, p.group_id, p.post_type, p.title, p.content, " +
			"         p.recruit_slots, p.status, p.created_at, u.name, g.name " +
			"ORDER BY CASE WHEN p.status = 'OPEN' THEN 0 ELSE 1 END, p.id DESC"
		);

		List<RecruitPostDTO> posts = new ArrayList<>();
		Connection conn = null;
		PreparedStatement ps = null;
		ResultSet rs = null;

		try {
			conn = DBUtil.getConnection();
			ps = conn.prepareStatement(sql.toString());
			for (int i = 0; i < params.size(); i++) {
				ps.setObject(i + 1, params.get(i));
			}

			rs = ps.executeQuery();
			while (rs.next()) {
				RecruitPostDTO post = new RecruitPostDTO();
				post.setId(rs.getLong("id"));
				post.setAuthorId(rs.getLong("author_id"));

				long groupId = rs.getLong("group_id");
				post.setGroupId(rs.wasNull() ? null : groupId);

				post.setPostType(rs.getString("post_type"));
				post.setTitle(rs.getString("title"));
				post.setContent(rs.getString("content"));
				post.setRecruitSlots(rs.getInt("recruit_slots"));
				post.setApprovedCount(rs.getInt("approved_count"));
				post.setStatus(rs.getString("status"));
				post.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
				post.setAuthorName(rs.getString("author_name"));
				post.setGroupName(rs.getString("group_name"));
				String kwCsv = rs.getString("keywords_csv");
				
				if (kwCsv != null && !kwCsv.isBlank()) {
					post.setKeywords(Arrays.asList(kwCsv.split(",")));
				} else {
					post.setKeywords(new ArrayList<>());
				}
				posts.add(post);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(rs, ps, conn);
		}
		return posts;
	}
}