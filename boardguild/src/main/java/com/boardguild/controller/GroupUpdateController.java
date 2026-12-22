package com.boardguild.controller;

import java.io.IOException;

import com.boardguild.dao.GroupDAO;
import com.boardguild.dto.UserDTO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/groupUpdate")
public class GroupUpdateController extends HttpServlet {
	private static final long serialVersionUID = 1L;

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");
		HttpSession session = request.getSession(false);
		UserDTO user = (session == null) ? null : (UserDTO) session.getAttribute("USER");
		String ctx = request.getContextPath();
		if (user == null) {
			response.sendRedirect(ctx + "/user/login.jsp");
			return;
		}

		long groupId;
		try {
			groupId = Long.parseLong(request.getParameter("groupId"));
		} catch (NumberFormatException e) {
			response.sendRedirect(ctx + "/mypage");
			return;
		}

		String groupType = "PARTY".equals(request.getParameter("groupType")) ? "PARTY" : "GUILD";
		String name = trim(request.getParameter("name"));
		String region = trim(request.getParameter("region"));
		String description = trim(request.getParameter("description"));
		int maxMembers = 4;
		try {
			maxMembers = Integer.parseInt(request.getParameter("maxMembers"));
			if (maxMembers < 2 || maxMembers > 100) maxMembers = 4;
		} catch (NumberFormatException ignored) {}

		if (name.isEmpty()) {
			session.setAttribute("FLASH_MSG", "모임 이름을 입력해 주세요.");
			response.sendRedirect(ctx + "/mypage");
			return;
		}

		try {
			GroupDAO groupDAO = new GroupDAO();
			boolean ok = groupDAO.updateGroup(groupId, user.getId(), groupType, name, region, description, maxMembers);
			session.setAttribute("FLASH_MSG", ok ? "모임 정보가 수정되었습니다." : "수정 권한이 없거나 모임을 찾을 수 없습니다.");
		} catch (Exception e) {
			e.printStackTrace();
			session.setAttribute("FLASH_MSG", "모임 수정 중 오류가 발생했습니다.");
		}
		response.sendRedirect(ctx + "/mypage");
	}

	private String trim(String v) {
		return v == null ? "" : v.trim();
	}
}