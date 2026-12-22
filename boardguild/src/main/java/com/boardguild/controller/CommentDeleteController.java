package com.boardguild.controller;

import java.io.IOException;

import com.boardguild.dao.CommentDAO;
import com.boardguild.dto.UserDTO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/commentDelete")
public class CommentDeleteController extends HttpServlet {
	private static final long serialVersionUID = 1L;

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");

		HttpSession session = request.getSession(false);
		UserDTO user = (session == null) ? null : (UserDTO) session.getAttribute("USER");
		if (user == null) {
			response.sendRedirect(request.getContextPath() + "/user/login.jsp");
			return;
		}

		long commentId;
		try {
			commentId = Long.parseLong(request.getParameter("commentId"));
			if (commentId <= 0) {
				response.sendRedirect(request.getContextPath() + "/index");
				return;
			}
		} catch (NumberFormatException e) {
			response.sendRedirect(request.getContextPath() + "/index");
			return;
		}

		String postIdRaw = request.getParameter("postId");
		String redirectUrl = request.getContextPath() + "/index";
		if (postIdRaw != null && !postIdRaw.isBlank()) {
			try {
				long postId = Long.parseLong(postIdRaw.trim());
				if (postId > 0) {
					redirectUrl = request.getContextPath() + "/detail?id=" + postId;
				}
			} catch (NumberFormatException ignored) {
			}
		}

		try {
			CommentDAO commentDAO = new CommentDAO();
			boolean deleted = commentDAO.deleteComment(commentId, user.getId());
			if (!deleted) {
				session.setAttribute("COMMENT_ERROR", "댓글을 삭제할 권한이 없거나 이미 삭제되었습니다.");
			}
		} catch (Exception e) {
			e.printStackTrace();
			session.setAttribute("COMMENT_ERROR", "댓글 삭제 중 오류가 발생했습니다.");
		}

		response.sendRedirect(redirectUrl);
	}
}