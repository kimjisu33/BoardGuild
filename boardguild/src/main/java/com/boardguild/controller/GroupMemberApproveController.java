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

@WebServlet("/groupMemberApprove")
public class GroupMemberApproveController extends HttpServlet {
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
		long targetUserId;
		try {
			groupId = Long.parseLong(request.getParameter("groupId"));
			targetUserId = Long.parseLong(request.getParameter("userId"));
		} catch (NumberFormatException e) {
			response.sendRedirect(ctx + "/mypage");
			return;
		}

		String action = request.getParameter("action");
		GroupDAO groupDAO = new GroupDAO();

		try {
			if ("REJECT".equals(action)) {
				boolean ok = groupDAO.rejectMember(groupId, targetUserId, user.getId());
				session.setAttribute("FLASH_MSG", ok ? "참가 신청을 거절했습니다." : "거절할 신청을 찾을 수 없습니다.");
			} else {
				String result = groupDAO.approveMember(groupId, targetUserId, user.getId());
				String msg = switch (result) {
					case "APPROVED" -> "참가 신청을 승인했습니다.";
					case "FULL" -> "모임 정원이 가득 차서 승인할 수 없습니다.";
					case "NOT_OWNER" -> "승인 권한이 없습니다.";
					case "NOT_FOUND" -> "대기 중인 신청을 찾을 수 없습니다.";
					default -> "승인 처리 중 오류가 발생했습니다.";
				};
				session.setAttribute("FLASH_MSG", msg);
			}
		} catch (Exception e) {
			e.printStackTrace();
			session.setAttribute("FLASH_MSG", "신청 처리 중 오류가 발생했습니다.");
		}

		response.sendRedirect(ctx + "/mypage");
	}
}