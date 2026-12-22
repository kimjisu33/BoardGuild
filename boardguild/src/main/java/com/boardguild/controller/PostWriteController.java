package com.boardguild.controller;

import java.io.IOException;
import java.util.List;

import com.boardguild.dao.GroupDAO;
import com.boardguild.dao.PostDAO;
import com.boardguild.dto.GroupDTO;
import com.boardguild.dto.UserDTO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/postWrite")
public class PostWriteController extends HttpServlet {
	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession session = request.getSession(false);
		UserDTO user = (session == null) ? null : (UserDTO) session.getAttribute("USER");
		if (user == null) {
			response.sendRedirect(request.getContextPath() + "/user/login.jsp");
			return;
		}

		GroupDAO gdao = new GroupDAO();
		request.setAttribute("GROUPS", gdao.loadMyGroups(user.getId()));
		request.getRequestDispatcher("/post/write.jsp").forward(request, response);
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

		String postType = trimOrDefault(request.getParameter("postType"), "PARTY_RECRUIT");
		if (!"PARTY_RECRUIT".equals(postType) && !"GUILD_RECRUIT".equals(postType)) {
			postType = "PARTY_RECRUIT";
		}

		String groupIdRaw = request.getParameter("groupId");
		long groupId = -1L;
		if (groupIdRaw != null && !groupIdRaw.isBlank()) {
			try {
				groupId = Long.parseLong(groupIdRaw.trim());
			} catch (NumberFormatException ignored) {
				groupId = -1L;
			}
		}

		String title = trimOrDefault(request.getParameter("title"), "");
		String content = trimOrDefault(request.getParameter("content"), "");
		String[] keywords = request.getParameterValues("keywords");

		GroupDAO gdao = new GroupDAO();
		List<GroupDTO> myGroups = gdao.loadMyGroups(user.getId());

		GroupDTO selectedGroup = null;
		if (groupId > 0) {
			for (GroupDTO g : myGroups) {
				if (g.getId() == groupId) {
					selectedGroup = g;
					break;
				}
			}
		}

		if (selectedGroup == null) {
			request.setAttribute("ERROR", "연결할 모임을 반드시 선택해 주세요.");
			request.setAttribute("GROUPS", myGroups);
			request.getRequestDispatcher("/post/write.jsp").forward(request, response);
			return;
		}

		if (title.isEmpty() || content.isEmpty()) {
			request.setAttribute("ERROR", "제목과 내용을 모두 입력해 주세요.");
			request.setAttribute("GROUPS", myGroups);
			request.getRequestDispatcher("/post/write.jsp").forward(request, response);
			return;
		}

		int recruitSlots = Math.max(1, selectedGroup.getMaxMembers());

		try {
			PostDAO pdao = new PostDAO();
			long postId = pdao.createPost(user.getId(), selectedGroup.getId(), postType, title, content, recruitSlots, keywords);
			response.sendRedirect(request.getContextPath() + "/detail?id=" + postId);
		} catch (Exception e) {
			e.printStackTrace();
			request.setAttribute("ERROR", "모집글 등록 중 오류가 발생했습니다.");
			request.setAttribute("GROUPS", myGroups);
			request.getRequestDispatcher("/post/write.jsp").forward(request, response);
		}
	}

	private String trimOrDefault(String value, String fallback) {
		return (value == null) ? fallback : value.trim();
	}
}