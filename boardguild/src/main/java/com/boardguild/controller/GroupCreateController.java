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

@WebServlet("/groupCreate")
public class GroupCreateController extends HttpServlet {
	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession session = request.getSession(false);
		UserDTO user = (session == null) ? null : (UserDTO) session.getAttribute("USER");
		if (user == null) {
			response.sendRedirect(request.getContextPath() + "/user/login.jsp");
			return;
		}

		request.getRequestDispatcher("/group/create.jsp").forward(request, response);
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");

		HttpSession session = request.getSession(false);
		UserDTO user = (session == null) ? null : (UserDTO) session.getAttribute("USER");
		if (user == null) {
			response.sendRedirect(request.getContextPath() + "/user/login.jsp");
			return;
		}

		String groupType = trimOrDefault(request.getParameter("groupType"), "GUILD");
		if (!"GUILD".equals(groupType) && !"PARTY".equals(groupType)) {
			groupType = "GUILD";
		}

		String name = trimOrDefault(request.getParameter("name"), "");
		String region = trimOrDefault(request.getParameter("region"), "");
		String description = trimOrDefault(request.getParameter("description"), "");

		int maxMembers = 4;
		try {
			maxMembers = Integer.parseInt(request.getParameter("maxMembers"));
			if (maxMembers < 2 || maxMembers > 100) {
				maxMembers = 4;
			}
		} catch (NumberFormatException ignored) {
			maxMembers = 4;
		}

		if (name.isEmpty()) {
			request.setAttribute("ERROR", "모임 이름을 입력해 주세요.");
			request.getRequestDispatcher("/group/create.jsp").forward(request, response);
			return;
		}

		try {
			GroupDAO gdao = new GroupDAO();
			// 프로젝트의 GroupDAO 메서드 시그니처에 맞춰 호출하세요.
			// 예: long groupId = gdao.createGroup(user.getId(), groupType, name, region, description, maxMembers);
			gdao.createGroup(user.getId(), groupType, name, region, description, maxMembers);
			response.sendRedirect(request.getContextPath() + "/index");
		} catch (Exception e) {
			e.printStackTrace();
			request.setAttribute("ERROR", "모임 생성 중 오류가 발생했습니다.");
			request.getRequestDispatcher("/group/create.jsp").forward(request, response);
		}
	}

	private String trimOrDefault(String value, String fallback) {
		return (value == null) ? fallback : value.trim();
	}
}