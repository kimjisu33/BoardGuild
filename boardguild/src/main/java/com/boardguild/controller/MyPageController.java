package com.boardguild.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.boardguild.dao.GroupDAO;
import com.boardguild.dto.GroupDTO;
import com.boardguild.dto.UserDTO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/mypage")
public class MyPageController extends HttpServlet {
	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession session = request.getSession(false);
		UserDTO user = (session == null) ? null : (UserDTO) session.getAttribute("USER");
		if (user == null) {
			response.sendRedirect(request.getContextPath() + "/user/login.jsp");
			return;
		}

		GroupDAO groupDAO = new GroupDAO();
		List<GroupDTO> myGroups = groupDAO.loadMyGroups(user.getId());
		List<GroupDTO> joinedGroups = groupDAO.findJoinedGroups(user.getId());

		List<GroupDTO> myGuilds = new ArrayList<>();
		List<GroupDTO> myParties = new ArrayList<>();
		for (GroupDTO g : myGroups) {
			if ("PARTY".equals(g.getGroupType())) {
				myParties.add(g);
			} else {
				myGuilds.add(g);
			}
		}

		List<GroupDTO> joinedGuilds = new ArrayList<>();
		List<GroupDTO> joinedParties = new ArrayList<>();
		for (GroupDTO g : joinedGroups) {
			if ("PARTY".equals(g.getGroupType())) {
				joinedParties.add(g);
			} else {
				joinedGuilds.add(g);
			}
		}

		request.setAttribute("PENDING_MEMBERS_BY_GROUP", groupDAO.findPendingMembersByOwner(user.getId()));
		request.setAttribute("MY_GUILDS", myGuilds);
		request.setAttribute("MY_PARTIES", myParties);
		request.setAttribute("JOINED_GUILDS", joinedGuilds);
		request.setAttribute("JOINED_PARTIES", joinedParties);
		request.getRequestDispatcher("/user/mypage.jsp").forward(request, response);
	}
}