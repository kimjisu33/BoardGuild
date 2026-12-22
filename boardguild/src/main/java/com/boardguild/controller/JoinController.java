package com.boardguild.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

import com.boardguild.dao.UserDAO;
import com.boardguild.util.PasswordUtil;


/**
 * Servlet implementation class JoinController
 */
@WebServlet("/join")  // url-patthern : 이 서블릿에 대한 URL 주소명 
public class JoinController extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public JoinController() {
        super();
        // 초기화 작업
    }


	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
    @Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

    	request.setCharacterEncoding("UTF-8");
    	
    	// 입력한 필드 값들을 가져오기
    	String email = request.getParameter("email");
		String name = request.getParameter("name");
		String pwd = PasswordUtil.hashPassword(request.getParameter("pwd"));
		String region = request.getParameter("region");
		
		UserDAO dao = new UserDAO();
		// 이름이 중복인지 체크하기
		if (dao.isExists(name)) {
			request.setAttribute("ERROR", "이미 존재하는 아이디입니다. 아이디: " + name);
			RequestDispatcher rd = request.getRequestDispatcher("user/joinFail.jsp");
			rd.forward(request, response);
			return;
		}
		int result = dao.signUp(email,name,pwd, region);
		if (result == 1) {
			// 회원 가입 성공
			response.sendRedirect("user/joinSuccess.jsp");
		} else {
			request.setAttribute("ERROR", "회원가입 중에 오류가 발생했습니다. INSERT 오류");
			RequestDispatcher rd = request.getRequestDispatcher("user/joinFail.jsp");
			rd.forward(request, response);
		}
	}

}






















