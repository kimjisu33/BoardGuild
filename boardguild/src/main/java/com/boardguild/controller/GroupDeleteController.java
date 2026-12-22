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

@WebServlet("/groupDelete")
public class GroupDeleteController extends HttpServlet {
	private static final long serialVersionUID = 1L;

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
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

		try {
			GroupDAO groupDAO = new GroupDAO();
			boolean ok = groupDAO.deleteGroup(groupId, user.getId());
			session.setAttribute("FLASH_MSG", ok ? "모임이 삭제되었습니다." : "삭제 권한이 없거나 모임을 찾을 수 없습니다.");
		} catch (Exception e) {
			e.printStackTrace();
			session.setAttribute("FLASH_MSG", "모임 삭제 중 오류가 발생했습니다.");
		}
		response.sendRedirect(ctx + "/mypage");
	}
}