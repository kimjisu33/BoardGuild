<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<header class="topbar">
  <div class="topbar-inner">
    <a class="brand" href="${ctx}/index">
      <span class="brand-badge">BG</span>
      <span>Board Guild</span>
    </a>
    <nav class="nav-links">
      <c:choose>
        <c:when test="${not empty sessionScope.USER}">
          <a class="btn btn-sm btn-primary" href="${ctx}/groupCreate">모임 생성</a>
          <a class="btn btn-sm btn-accent" href="${ctx}/postWrite">모집 글 작성</a>
          
          <a  href="${ctx}/mypage"><span class="muted"><strong><c:out value="${sessionScope.USER.name}" /></strong>님</span></a>
          
          <a class="btn btn-sm btn-accent" href="${ctx}/logout">로그아웃</a>
        </c:when>
        <c:otherwise>
          <a class="btn btn-sm" href="${ctx}/user/login.jsp">로그인</a>
          <a class="btn btn-sm btn-primary" href="${ctx}/user/join.jsp">회원가입</a>
        </c:otherwise>
      </c:choose>
    </nav>
  </div>
</header>