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

@WebServlet("/groupApply")
public class GroupApplyController extends HttpServlet {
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
			if (groupId <= 0) {
				response.sendRedirect(ctx + "/index");
				return;
			}
		} catch (NumberFormatException e) {
			response.sendRedirect(ctx + "/index");
			return;
		}

		String postIdRaw = request.getParameter("postId");
		String fallbackUrl = ctx + "/index";
		if (postIdRaw != null && !postIdRaw.isBlank()) {
			try {
				long postId = Long.parseLong(postIdRaw.trim());
				if (postId > 0) {
					fallbackUrl = ctx + "/detail?id=" + postId;
				}
			} catch (NumberFormatException ignored) {
			}
		}

		GroupDAO groupDAO = new GroupDAO();
		String result = groupDAO.applyToGroup(groupId, user.getId());

		String message = switch (result) {
			case "APPLIED" -> "모임 참가 신청이 완료되었습니다.";
			case "ALREADY_APPLIED" -> "이미 신청했거나 참여 중인 모임입니다.";
			case "FULL" -> "모임 정원이 가득 찼습니다.";
			case "CLOSED" -> "현재 모집이 마감된 모임입니다.";
			case "NOT_FOUND" -> "존재하지 않는 모임입니다.";
			default -> "참가 신청 처리 중 오류가 발생했습니다.";
		};

		session.setAttribute("FLASH_MSG", message);

		String referer = request.getHeader("Referer");
		if (referer != null && referer.startsWith(request.getScheme() + "://" + request.getServerName())) {
			response.sendRedirect(referer);
		} else {
			response.sendRedirect(fallbackUrl);
		}
	}
}