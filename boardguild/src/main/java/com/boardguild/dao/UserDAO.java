package com.boardguild.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.boardguild.dto.UserDTO;
import com.boardguild.util.DBUtil;

public class UserDAO {
	public int signUp(String email, String name, String passwordHash, String region) {
		Connection conn = null;
		PreparedStatement stmt = null;
		int result = 0;
		try {
			conn = DBUtil.getConnection();
			String sql = "INSERT INTO users (email, password_hash, name, region) VALUES (?, ?, ?, ?)";
			stmt = conn.prepareStatement(sql);
			stmt.setString(1, email);
			stmt.setString(2, passwordHash);
			stmt.setString(3, name);
			stmt.setString(4, region);
			result = stmt.executeUpdate();
		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(stmt, conn);
		}
		return result;
	}

	public boolean isExists(String name) {
		boolean isIdFound = false;
		String sql = "SELECT 1 FROM users WHERE name = ?";
		Connection conn = null;
		PreparedStatement stmt = null;
		ResultSet rs = null;
		try {
			conn = DBUtil.getConnection();
			stmt = conn.prepareStatement(sql);
			stmt.setString(1, name);
			rs = stmt.executeQuery();
			if (rs.next()) isIdFound = true;
		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(rs, stmt, conn);
		}
		return isIdFound;
	}

	public UserDTO login(String email, String passwordHash) {
		UserDTO user = null;
		String sql = "SELECT id, email, password_hash, name, region, created_at FROM users WHERE email = ? AND password_hash = ?";
		Connection conn = null;
		PreparedStatement stmt = null;
		ResultSet rs = null;
		try {
			conn = DBUtil.getConnection();
			stmt = conn.prepareStatement(sql);
			stmt.setString(1, email);
			stmt.setString(2, passwordHash);
			rs = stmt.executeQuery();
			if (rs.next()) {
				user = new UserDTO(
					rs.getLong("id"),
					rs.getString("email"),
					rs.getString("password_hash"),
					rs.getString("name"),
					rs.getString("region"),
					String.valueOf(rs.getTimestamp("created_at"))
				);
			}
		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(rs, stmt, conn);
		}
		return user;
	}
}