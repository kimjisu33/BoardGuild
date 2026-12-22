package com.boardguild.controller;

import java.io.IOException;

import com.boardguild.dao.CommentDAO;
import com.boardguild.dao.PostDAO;
import com.boardguild.dto.RecruitPostDTO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/detail")
public class PostDetailController extends HttpServlet {
	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String idRaw = request.getParameter("id");
		long postId;
		try {
			postId = Long.parseLong(idRaw == null ? "" : idRaw.trim());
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
			RecruitPostDTO post = postDAO.findPostById(postId);
			if (post == null) {
				request.setAttribute("ERROR", "존재하지 않는 모집 글입니다.");
				request.getRequestDispatcher("/index.jsp").forward(request, response);
				return;
			}

			CommentDAO commentDAO = new CommentDAO();
			request.setAttribute("COMMENTS", commentDAO.findByPostId(postId));
			
			request.setAttribute("POST", post);
			request.getRequestDispatcher("/post/detail.jsp").forward(request, response);
		} catch (Exception e) {
			e.printStackTrace();
			request.setAttribute("ERROR", "모집 글을 불러오는 중 오류가 발생했습니다.");
			request.getRequestDispatcher("/index.jsp").forward(request, response);
		}
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		doGet(request, response);
	}
}