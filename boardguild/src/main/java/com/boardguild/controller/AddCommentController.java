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

@WebServlet("/addComment")
public class AddCommentController extends HttpServlet {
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

		long postId;
		try {
			postId = Long.parseLong(request.getParameter("postId"));
			if (postId <= 0) {
				response.sendRedirect(request.getContextPath() + "/index");
				return;
			}
		} catch (NumberFormatException e) {
			response.sendRedirect(request.getContextPath() + "/index");
			return;
		}

		String content = request.getParameter("content");
		content = (content == null) ? "" : content.trim();
		if (content.isEmpty()) {
			session.setAttribute("COMMENT_ERROR", "댓글 내용을 입력해 주세요.");
			response.sendRedirect(request.getContextPath() + "/detail?id=" + postId);
			return;
		}

		try {
			CommentDAO commentDAO = new CommentDAO();
			commentDAO.insertComment(postId, user.getId(), content);
		} catch (Exception e) {
			e.printStackTrace();
			session.setAttribute("COMMENT_ERROR", "댓글 등록 중 오류가 발생했습니다.");
		}

		response.sendRedirect(request.getContextPath() + "/detail?id=" + postId);
	}
}