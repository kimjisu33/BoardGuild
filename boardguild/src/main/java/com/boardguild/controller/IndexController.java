package com.boardguild.controller;

import java.io.IOException;
import java.util.List;

import com.boardguild.dao.PostDAO;
import com.boardguild.dto.RecruitPostDTO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/index")
public class IndexController extends HttpServlet {
	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String type = request.getParameter("type");
		String q = request.getParameter("q");
		String keyword = request.getParameter("keyword");

		PostDAO postDAO = new PostDAO();
		List<RecruitPostDTO> posts = postDAO.searchRecruitPosts(type, q, keyword);

		request.setAttribute("GROUP_TYPE", type);
		request.setAttribute("POSTS", posts);
		request.getRequestDispatcher("/index_view.jsp").forward(request, response);
	}
}