package com.boardguild.controller;

import java.io.IOException;

import com.boardguild.dao.PostDAO;
import com.boardguild.dto.UserDTO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/postDelete")
public class PostDeleteController extends HttpServlet {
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

		try {
			PostDAO postDAO = new PostDAO();
			boolean deleted = postDAO.deletePost(postId, user.getId());
			if (!deleted) {
				session.setAttribute("COMMENT_ERROR", "게시글을 삭제할 권한이 없거나 이미 삭제되었습니다.");
				response.sendRedirect(request.getContextPath() + "/detail?id=" + postId);
				return;
			}
			response.sendRedirect(request.getContextPath() + "/index");
		} catch (Exception e) {
			e.printStackTrace();
			session.setAttribute("COMMENT_ERROR", "게시글 삭제 중 오류가 발생했습니다.");
			response.sendRedirect(request.getContextPath() + "/detail?id=" + postId);
		}
	}
}