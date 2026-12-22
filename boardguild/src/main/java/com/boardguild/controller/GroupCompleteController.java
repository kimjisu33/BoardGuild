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

@WebServlet("/groupComplete")
public class GroupCompleteController extends HttpServlet {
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
			boolean ok = groupDAO.completeGroup(groupId, user.getId());
			session.setAttribute("FLASH_MSG", ok ? "모임을 완료(마감) 상태로 변경했습니다." : "완료 처리 권한이 없습니다.");
		} catch (Exception e) {
			e.printStackTrace();
			session.setAttribute("FLASH_MSG", "완료 처리 중 오류가 발생했습니다.");
		}
		response.sendRedirect(ctx + "/mypage");
	}
}