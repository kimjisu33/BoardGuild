package com.boardguild.dao;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

import com.boardguild.dto.GroupDTO;
import com.boardguild.util.DBUtil;

public class GroupDAO {

	public List<GroupDTO> findGroupsWithCounts(String groupType) {
		boolean hasType = "GUILD".equals(groupType) || "PARTY".equals(groupType);
		String sql =
			"SELECT g.id, g.group_type, g.name, g.region, g.max_members, g.status, g.description, " +
			"       COUNT(CASE WHEN gm.status = 'APPROVED' THEN 1 END) AS approved_count " +
			"FROM `groups` g " +
			"LEFT JOIN group_members gm ON gm.group_id = g.id " +
			(hasType ? "WHERE g.group_type = ? " : "") +
			"GROUP BY g.id, g.group_type, g.name, g.region, g.max_members, g.status, g.description " +
			"ORDER BY g.id DESC";

		List<GroupDTO> list = new ArrayList<>();
		Connection conn = null;
		PreparedStatement ps = null;
		ResultSet rs = null;
		try {
			conn = DBUtil.getConnection();
			ps = conn.prepareStatement(sql);
			if (hasType) {
				ps.setString(1, groupType);
			}
			rs = ps.executeQuery();
			while (rs.next()) {
				GroupDTO group = new GroupDTO(
						rs.getLong("id"),
						rs.getLong("owner_id"),
						rs.getString("group_type"),
						rs.getString("name"),
						rs.getString("region"),
						rs.getInt("max_members"),
						rs.getInt("approved_count"),
						rs.getString("status"),
						rs.getString("description"),
						rs.getObject("created_at", LocalDateTime.class)
						);
				list.add(group);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(rs, ps, conn);
		}
		return list;
	}

	public List<GroupDTO> loadMyGroups(long userId) {
		String sql =
			"SELECT g.id, g.owner_id, g.group_type, g.name, g.region, g.max_members, g.status, g.description, g.created_at, " +
			"       COUNT(CASE WHEN gm.status = 'APPROVED' THEN 1 END) AS approved_count " +
			"FROM `groups` g " +
			"LEFT JOIN group_members gm ON gm.group_id = g.id " +
			"WHERE g.owner_id = ? " +
			"GROUP BY g.id, g.owner_id, g.group_type, g.name, g.region, g.max_members, g.status, g.description, g.created_at " +
			"ORDER BY g.id DESC";

		List<GroupDTO> list = new ArrayList<>();
		Connection conn = null;
		PreparedStatement ps = null;
		ResultSet rs = null;
		try {
			conn = DBUtil.getConnection();
			ps = conn.prepareStatement(sql);
			ps.setLong(1, userId);
			rs = ps.executeQuery();
			while (rs.next()) {
				GroupDTO group = new GroupDTO();
				group.setId(rs.getLong("id"));
				group.setOwnerId(rs.getLong("owner_id"));
				group.setGroupType(rs.getString("group_type"));
				group.setName(rs.getString("name"));
				group.setRegion(rs.getString("region"));
				group.setMaxMembers(rs.getInt("max_members"));
				group.setApprovedCount(rs.getInt("approved_count"));
				group.setStatus(rs.getString("status"));
				group.setDescription(rs.getString("description"));
				group.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
				list.add(group);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(rs, ps, conn);
		}
		return list;
	}

	public String applyToGroup(long groupId, long userId) {
		String checkGroupSql = "SELECT status, max_members FROM `groups` WHERE id = ?";
		String checkMemberSql = "SELECT status FROM group_members WHERE group_id = ? AND user_id = ?";
		String countApprovedSql = "SELECT COUNT(*) FROM group_members WHERE group_id = ? AND status = 'APPROVED'";
		String insertSql = "INSERT INTO group_members (group_id, user_id, member_role, status) VALUES (?, ?, 'MEMBER', 'PENDING')";

		Connection conn = null;
		try {
			conn = DBUtil.getConnection();
			conn.setAutoCommit(false);

			String status;
			int maxMembers;
			try (PreparedStatement ps = conn.prepareStatement(checkGroupSql)) {
				ps.setLong(1, groupId);
				try (ResultSet rs = ps.executeQuery()) {
					if (!rs.next()) {
						conn.rollback();
						return "NOT_FOUND";
					}
					status = rs.getString("status");
					maxMembers = rs.getInt("max_members");
				}
			}

			if (!"OPEN".equals(status)) {
				conn.rollback();
				return "CLOSED";
			}

			try (PreparedStatement ps = conn.prepareStatement(checkMemberSql)) {
				ps.setLong(1, groupId);
				ps.setLong(2, userId);
				try (ResultSet rs = ps.executeQuery()) {
					if (rs.next()) {
						conn.rollback();
						return "ALREADY_APPLIED";
					}
				}
			}

			int approvedCount = 0;
			try (PreparedStatement ps = conn.prepareStatement(countApprovedSql)) {
				ps.setLong(1, groupId);
				try (ResultSet rs = ps.executeQuery()) {
					if (rs.next()) {
						approvedCount = rs.getInt(1);
					}
				}
			}

			if (approvedCount >= maxMembers) {
				conn.rollback();
				return "FULL";
			}

			try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
				ps.setLong(1, groupId);
				ps.setLong(2, userId);
				ps.executeUpdate();
			}

			conn.commit();
			return "APPLIED";
		} catch (Exception e) {
			if (conn != null) {
				try {
					conn.rollback();
				} catch (SQLException ignored) {
				}
			}
			e.printStackTrace();
			return "ERROR";
		} finally {
			DBUtil.close(conn);
		}
	}

	public long createGroup(long ownerId, String groupType, String name, String region, String description, int maxMembers)
			throws SQLException {
		String insertGroupSql =
			"INSERT INTO `groups` (owner_id, group_type, name, region, description, max_members, status, created_at) " +
			"VALUES (?, ?, ?, ?, ?, ?, 'OPEN', NOW())";

		String insertMemberSql =
			"INSERT INTO group_members (group_id, user_id, member_role, status, created_at) " +
			"VALUES (?, ?, 'LEADER', 'APPROVED', NOW())";

		Connection conn = null;
		PreparedStatement psGroup = null;
		PreparedStatement psMember = null;
		ResultSet rs = null;

		try {
			conn = DBUtil.getConnection();
			conn.setAutoCommit(false);

			psGroup = conn.prepareStatement(insertGroupSql, Statement.RETURN_GENERATED_KEYS);
			psGroup.setLong(1, ownerId);
			psGroup.setString(2, groupType);
			psGroup.setString(3, name);
			psGroup.setString(4, region.isBlank() ? null : region);
			psGroup.setString(5, description.isBlank() ? null : description);
			psGroup.setInt(6, maxMembers);

			int affected = psGroup.executeUpdate();
			if (affected == 0) {
				throw new SQLException("모임 생성에 실패했습니다.");
			}

			long groupId;
			rs = psGroup.getGeneratedKeys();
			if (rs.next()) {
				groupId = rs.getLong(1);
			} else {
				throw new SQLException("생성된 모임 ID를 가져오지 못했습니다.");
			}

			psMember = conn.prepareStatement(insertMemberSql);
			psMember.setLong(1, groupId);
			psMember.setLong(2, ownerId);
			psMember.executeUpdate();

			conn.commit();
			return groupId;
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
			throw new SQLException("모임 생성 중 오류 발생", e);
		} finally {
			if (conn != null) {
				try {
					conn.setAutoCommit(true);
				} catch (SQLException ignored) {
				}
			}
			DBUtil.close(rs, psMember, null);
			DBUtil.close(null, psGroup, conn);
		}
	}
	
	public List<GroupDTO> findJoinedGroups(long userId) {
		String sql =
			"SELECT g.id, g.owner_id, g.group_type, g.name, g.region, g.max_members, g.status, g.description, g.created_at, " +
			"       gm.member_role, gm.status AS member_status, " +
			"       COUNT(CASE WHEN gm2.status = 'APPROVED' THEN 1 END) AS approved_count " +
			"FROM group_members gm " +
			"JOIN `groups` g ON g.id = gm.group_id " +
			"LEFT JOIN group_members gm2 ON gm2.group_id = g.id " +
			"WHERE gm.user_id = ? AND g.owner_id <> ? AND gm.status = 'APPROVED' " +
			"GROUP BY g.id, g.owner_id, g.group_type, g.name, g.region, g.max_members, g.status, g.description, g.created_at, gm.member_role, gm.status " +
			"ORDER BY g.id DESC";

		List<GroupDTO> list = new ArrayList<>();
		Connection conn = null;
		PreparedStatement ps = null;
		ResultSet rs = null;
		try {
			conn = DBUtil.getConnection();
			ps = conn.prepareStatement(sql);
			ps.setLong(1, userId);
			ps.setLong(2, userId);
			rs = ps.executeQuery();
			while (rs.next()) {
				GroupDTO group = new GroupDTO();
				group.setId(rs.getLong("id"));
				group.setOwnerId(rs.getLong("owner_id"));
				group.setGroupType(rs.getString("group_type"));
				group.setName(rs.getString("name"));
				group.setRegion(rs.getString("region"));
				group.setMaxMembers(rs.getInt("max_members"));
				group.setApprovedCount(rs.getInt("approved_count"));
				group.setStatus(rs.getString("status"));
				group.setDescription(rs.getString("description"));
				group.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
				list.add(group);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(rs, ps, conn);
		}
		return list;
	}

	public boolean updateGroup(long groupId, long ownerId, String groupType, String name, String region,
			String description, int maxMembers) throws SQLException, ClassNotFoundException {
		String sql =
			"UPDATE `groups` " +
			"SET group_type = ?, name = ?, region = ?, description = ?, max_members = ? " +
			"WHERE id = ? AND owner_id = ?";
		Connection conn = null;
		PreparedStatement ps = null;
		try {
			conn = DBUtil.getConnection();
			ps = conn.prepareStatement(sql);
			ps.setString(1, groupType);
			ps.setString(2, name);
			ps.setString(3, region.isBlank() ? null : region);
			ps.setString(4, description.isBlank() ? null : description);
			ps.setInt(5, maxMembers);
			ps.setLong(6, groupId);
			ps.setLong(7, ownerId);
			return ps.executeUpdate() > 0;
		} finally {
			DBUtil.close(null, ps, conn);
		}
	}

	public boolean completeGroup(long groupId, long ownerId) throws SQLException {
		String updateGroupSql = "UPDATE `groups` SET status = 'CLOSED' WHERE id = ? AND owner_id = ?";
		String closePostsSql = "UPDATE recruit_posts SET status = 'CLOSED' WHERE group_id = ? AND author_id = ?";

		Connection conn = null;
		try {
			conn = DBUtil.getConnection();
			conn.setAutoCommit(false);

			int affected;
			try (PreparedStatement ps = conn.prepareStatement(updateGroupSql)) {
				ps.setLong(1, groupId);
				ps.setLong(2, ownerId);
				affected = ps.executeUpdate();
			}
			if (affected == 0) {
				conn.rollback();
				return false;
			}

			try (PreparedStatement ps = conn.prepareStatement(closePostsSql)) {
				ps.setLong(1, groupId);
				ps.setLong(2, ownerId);
				ps.executeUpdate();
			}

			conn.commit();
			return true;
		} catch (Exception e) {
			if (conn != null) {
				try { conn.rollback(); } catch (SQLException ignored) {}
			}
			if (e instanceof SQLException se) throw se;
			throw new SQLException("모임 완료 처리 중 오류 발생", e);
		} finally {
			if (conn != null) {
				try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
			}
			DBUtil.close(conn);
		}
	}

	public boolean deleteGroup(long groupId, long ownerId) throws SQLException {
		String deleteMembersSql =
			"DELETE gm FROM group_members gm " +
			"JOIN `groups` g ON g.id = gm.group_id " +
			"WHERE gm.group_id = ? AND g.owner_id = ?";
		String unlinkPostsSql = "UPDATE recruit_posts SET group_id = NULL WHERE group_id = ? AND author_id = ?";
		String deleteGroupSql = "DELETE FROM `groups` WHERE id = ? AND owner_id = ?";

		Connection conn = null;
		try {
			conn = DBUtil.getConnection();
			conn.setAutoCommit(false);

			int affected;
			try (PreparedStatement ps = conn.prepareStatement(deleteGroupSql)) {
				ps.setLong(1, groupId);
				ps.setLong(2, ownerId);
				affected = ps.executeUpdate();
			}
			if (affected == 0) {
				conn.rollback();
				return false;
			}

			try (PreparedStatement ps = conn.prepareStatement(unlinkPostsSql)) {
				ps.setLong(1, groupId);
				ps.setLong(2, ownerId);
				ps.executeUpdate();
			}

			try (PreparedStatement ps = conn.prepareStatement(deleteMembersSql)) {
				ps.setLong(1, groupId);
				ps.setLong(2, ownerId);
				ps.executeUpdate();
			}

			conn.commit();
			return true;
		} catch (Exception e) {
			if (conn != null) {
				try { conn.rollback(); } catch (SQLException ignored) {}
			}
			if (e instanceof SQLException se) throw se;
			throw new SQLException("모임 삭제 중 오류 발생", e);
		} finally {
			if (conn != null) {
				try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
			}
			DBUtil.close(conn);
		}
	}
	
	public static class PendingMember {
		private long groupId;
		private long userId;
		private String userName;
		private String status;

		public long getGroupId() { return groupId; }
		public void setGroupId(long groupId) { this.groupId = groupId; }
		public long getUserId() { return userId; }
		public void setUserId(long userId) { this.userId = userId; }
		public String getUserName() { return userName; }
		public void setUserName(String userName) { this.userName = userName; }
		public String getStatus() { return status; }
		public void setStatus(String status) { this.status = status; }
	}

	public Map<Long, List<PendingMember>> findPendingMembersByOwner(long ownerId) {
		String sql =
			"SELECT gm.group_id, gm.user_id, u.name AS user_name, gm.status " +
			"FROM group_members gm " +
			"JOIN `groups` g ON g.id = gm.group_id " +
			"JOIN users u ON u.id = gm.user_id " +
			"WHERE g.owner_id = ? AND gm.status = 'PENDING' " +
			"ORDER BY gm.group_id DESC, gm.user_id ASC";

		Map<Long, List<PendingMember>> map = new LinkedHashMap<>();
		Connection conn = null;
		PreparedStatement ps = null;
		ResultSet rs = null;
		try {
			conn = DBUtil.getConnection();
			ps = conn.prepareStatement(sql);
			ps.setLong(1, ownerId);
			rs = ps.executeQuery();
			while (rs.next()) {
				PendingMember m = new PendingMember();
				m.setGroupId(rs.getLong("group_id"));
				m.setUserId(rs.getLong("user_id"));
				m.setUserName(rs.getString("user_name"));
				m.setStatus(rs.getString("status"));
				map.computeIfAbsent(m.getGroupId(), k -> new ArrayList<>()).add(m);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(rs, ps, conn);
		}
		return map;
	}

	public String approveMember(long groupId, long targetUserId, long ownerId) {
		String lockGroupSql = "SELECT max_members FROM `groups` WHERE id = ? AND owner_id = ? FOR UPDATE";
		String countApprovedSql = "SELECT COUNT(*) FROM group_members WHERE group_id = ? AND status = 'APPROVED'";
		String updateSql = "UPDATE group_members SET status = 'APPROVED' WHERE group_id = ? AND user_id = ? AND status = 'PENDING'";

		Connection conn = null;
		try {
			conn = DBUtil.getConnection();
			conn.setAutoCommit(false);

			int maxMembers;
			try (PreparedStatement ps = conn.prepareStatement(lockGroupSql)) {
				ps.setLong(1, groupId);
				ps.setLong(2, ownerId);
				try (ResultSet rs = ps.executeQuery()) {
					if (!rs.next()) {
						conn.rollback();
						return "NOT_OWNER";
					}
					maxMembers = rs.getInt("max_members");
				}
			}

			int approvedCount = 0;
			try (PreparedStatement ps = conn.prepareStatement(countApprovedSql)) {
				ps.setLong(1, groupId);
				try (ResultSet rs = ps.executeQuery()) {
					if (rs.next()) approvedCount = rs.getInt(1);
				}
			}

			if (approvedCount >= maxMembers) {
				conn.rollback();
				return "FULL";
			}

			int updated;
			try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
				ps.setLong(1, groupId);
				ps.setLong(2, targetUserId);
				updated = ps.executeUpdate();
			}

			if (updated == 0) {
				conn.rollback();
				return "NOT_FOUND";
			}

			conn.commit();
			return "APPROVED";
		} catch (Exception e) {
			if (conn != null) {
				try { conn.rollback(); } catch (SQLException ignored) {}
			}
			e.printStackTrace();
			return "ERROR";
		} finally {
			if (conn != null) {
				try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
			}
			DBUtil.close(conn);
		}
	}

	public boolean rejectMember(long groupId, long targetUserId, long ownerId) throws SQLException, ClassNotFoundException {
		String sql =
			"DELETE gm FROM group_members gm " +
			"JOIN `groups` g ON g.id = gm.group_id " +
			"WHERE gm.group_id = ? AND gm.user_id = ? AND g.owner_id = ? AND gm.status = 'PENDING'";
		Connection conn = null;
		PreparedStatement ps = null;
		try {
			conn = DBUtil.getConnection();
			ps = conn.prepareStatement(sql);
			ps.setLong(1, groupId);
			ps.setLong(2, targetUserId);
			ps.setLong(3, ownerId);
			return ps.executeUpdate() > 0;
		} finally {
			DBUtil.close(null, ps, conn);
		}
	}
	
	public boolean leaveGroup(long groupId, long userId) throws SQLException, ClassNotFoundException {
		String sql =
			"DELETE gm FROM group_members gm " +
			"JOIN `groups` g ON g.id = gm.group_id " +
			"WHERE gm.group_id = ? AND gm.user_id = ? AND g.owner_id <> ?";

		Connection conn = null;
		PreparedStatement ps = null;
		try {
			conn = DBUtil.getConnection();
			ps = conn.prepareStatement(sql);
			ps.setLong(1, groupId);
			ps.setLong(2, userId);
			ps.setLong(3, userId);
			return ps.executeUpdate() > 0;
		} finally {
			DBUtil.close(null, ps, conn);
		}
	}
}