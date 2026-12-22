<%@ page contentType="text/html; charset=UTF-8" %>
<%
  String q = request.getQueryString();
  String target = request.getContextPath() + "/index" + (q != null && !q.isBlank() ? "?" + q : "");
  response.sendRedirect(target);
%>