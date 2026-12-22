<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="currentUserId" value="${not empty sessionScope.USER ? sessionScope.USER.id : -1}" />
<!DOCTYPE html>
<html lang="ko">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Board Guild</title>
  <style>
  :root {
    --bg: #f6f4ef;
    --surface: #ffffff;
    --surface-2: #efece4;
    --ink: #1b1d21;
    --muted: #5c626d;
    --border: #ded8cc;
    --primary: #1f5c4d;
    --primary-ink: #ffffff;
    --accent: #c87d20;
    --accent-soft: #fdf2e3;
    --danger: #b83b3b;
    --radius: 14px;
    --shadow: 0 8px 24px rgba(27, 29, 33, 0.06);
  }
  * { box-sizing: border-box; }
  body {
    margin: 0;
    font-family: "Pretendard", "Apple SD Gothic Neo", "Malgun Gothic", system-ui, sans-serif;
    background: radial-gradient(circle at top right, #ebe5d8 0%, var(--bg) 52%);
    color: var(--ink);
    line-height: 1.55;
  }
  a { color: inherit; text-decoration: none; }
  .container { max-width: 1040px; margin: 0 auto; padding: 24px 20px 64px; }
  .topbar {
    position: sticky; top: 0; z-index: 20;
    backdrop-filter: blur(10px);
    background: rgba(246, 244, 239, 0.88);
    border-bottom: 1px solid var(--border);
  }
  .topbar-inner {
    max-width: 1040px; margin: 0 auto; padding: 14px 20px;
    display: flex; align-items: center; justify-content: space-between; gap: 16px;
  }
  .brand { display: flex; align-items: center; gap: 10px; font-weight: 800; font-size: 1.08rem; letter-spacing: -0.02em; }
  .brand-badge {
    width: 34px; height: 34px; border-radius: 10px;
    background: var(--primary); color: var(--primary-ink);
    display: grid; place-items: center; font-size: 0.95rem;
  }
  .nav-links { display: flex; align-items: center; gap: 10px; flex-wrap: wrap; }
  .btn {
    display: inline-flex; align-items: center; justify-content: center; gap: 6px;
    padding: 10px 16px; border-radius: 10px; border: 1px solid var(--border);
    background: var(--surface); color: var(--ink); font-weight: 600; font-size: 0.92rem; cursor: pointer;
  }
  .btn-primary { background: var(--primary); color: var(--primary-ink); border-color: var(--primary); }
  .btn-accent { background: var(--accent-soft); color: #8f540d; border-color: #e8c798; }
  .btn-danger { background: #fdf0f0; color: var(--danger); border-color: #e7b8b8; }
  .btn-sm { padding: 7px 12px; font-size: 0.84rem; border-radius: 8px; }
  .section { margin-top: 24px; }
  .section-head { display: flex; align-items: baseline; justify-content: space-between; gap: 12px; margin-bottom: 14px; flex-wrap: wrap; }
  .muted { color: var(--muted); font-size: 0.9rem; }
  .grid-2 { display: grid; grid-template-columns: repeat(auto-fit, minmax(300px, 1fr)); gap: 16px; }
  .card {
    background: var(--surface); border: 1px solid var(--border);
    border-radius: var(--radius); padding: 22px; box-shadow: var(--shadow);
  }
  .card-top { display: flex; justify-content: space-between; align-items: center; gap: 8px; margin-bottom: 10px; }
  .pill { display: inline-flex; align-items: center; padding: 4px 10px; border-radius: 999px; font-size: 0.78rem; font-weight: 700; }
  .pill-guild { background: #e3f1ed; color: var(--primary); }
  .pill-party { background: var(--accent-soft); color: #9a5b10; }
  .pill-open { background: #e8f5e9; color: #256029; }
  .pill-closed { background: #f1f3f5; color: #5c626d; }
  .chips { display: flex; flex-wrap: wrap; gap: 6px; margin-top: 12px; }
  .chip {
    padding: 6px 12px; border-radius: 999px; border: 1px solid var(--border);
    background: var(--surface-2); font-size: 0.84rem; font-weight: 600; cursor: pointer;
  }
  .chip.active { background: var(--primary); color: #fff; border-color: var(--primary); }
  .form-wrap { max-width: 680px; margin: 24px auto; }
  .form-group { margin-bottom: 16px; }
  .form-group label { display: block; font-size: 0.9rem; font-weight: 700; margin-bottom: 6px; }
  .input, select, textarea {
    width: 100%; padding: 11px 13px; border-radius: 10px;
    border: 1px solid var(--border); background: #fff; color: var(--ink);
    font-size: 0.95rem; font-family: inherit;
  }
  textarea { min-height: 160px; resize: vertical; }
  .meta-row { display: flex; flex-wrap: wrap; gap: 12px; font-size: 0.88rem; color: var(--muted); margin-top: 10px; }
  .content-body { white-space: pre-wrap; margin-top: 18px; padding-top: 18px; border-top: 1px solid var(--border); }
  .comment-item { padding: 14px 0; border-bottom: 1px solid var(--border); }
  .comment-item:last-child { border-bottom: none; }
  .comment-head { display: flex; justify-content: space-between; align-items: center; gap: 8px; font-size: 0.86rem; }
  .error-text { color: var(--danger); font-weight: 600; }
  </style>
</head>
<body>
<%@ include file="../header.jsp" %>

  <main class="container">
  	<c:if test="${not empty sessionScope.FLASH_MSG}">
    	<div class="card" style="margin-bottom:14px; padding:12px 16px;">
     		<c:out value="${sessionScope.FLASH_MSG}" />
  		</div>
   		<c:remove var="FLASH_MSG" scope="session" />
  	</c:if>
  	
    <div style="margin-bottom:14px; display:flex; gap:8px; flex-wrap:wrap; align-items:center;">
      <a class="btn btn-sm" href="${ctx}/index">← 목록으로</a>
      <c:if test="${not empty POST and currentUserId gt 0 and currentUserId eq POST.authorId}">
        <form action="${ctx}/postDelete" method="post" style="margin:0;">
          <input type="hidden" name="postId" value="${POST.id}">
          <button type="submit" class="btn btn-sm btn-danger">게시글 삭제</button>
        </form>
      </c:if>
    </div>

    <article class="card">
      <c:choose>
        <c:when test="${empty POST}">
          <p class="muted" style="margin:0;">게시글 정보를 불러올 수 없습니다. 컨트롤러에서 <code>POST</code> 속성을 전달해 주세요.</p>
        </c:when>
        <c:otherwise>
          <c:set var="pType" value="${not empty POST.postType ? POST.postType : 'PARTY_RECRUIT'}" />
          <c:set var="pStatus" value="${not empty POST.status ? POST.status : 'OPEN'}" />
          <c:set var="isGuildPost" value="${pType eq 'GUILD_RECRUIT'}" />
          <c:set var="isOpen" value="${pStatus eq 'OPEN'}" />

          <div class="card-top">
            <span class="pill ${isGuildPost ? 'pill-guild' : 'pill-party'}">
              <c:choose>
                <c:when test="${isGuildPost}">길드 모집</c:when>
                <c:otherwise>파티 모집</c:otherwise>
              </c:choose>
            </span>
            <span class="pill ${isOpen ? 'pill-open' : 'pill-closed'}">
              <c:out value="${pStatus}" />
            </span>
          </div>

          <h1 style="margin:0 0 8px; font-size:1.55rem;"><c:out value="${POST.title}" /></h1>
          <div class="meta-row">
            <span>작성자: <c:out value="${not empty POST.authorName ? POST.authorName : '-'}" /></span>
            <span>모집 자리: <c:out value="${POST.recruitSlots}" />명</span>
            <c:if test="${not empty POST.groupName}">
              <span>모임: <c:out value="${POST.groupName}" /></span>
            </c:if>
            <c:if test="${not empty POST.createdAt}">
              <span>작성일: <c:out value="${POST.createdAt}" /></span>
            </c:if>
          </div>

          <c:if test="${not empty POST.keywords}">
            <div class="chips">
              <c:forEach var="kw" items="${POST.keywords}">
                <span class="chip active">#<c:out value="${kw}" /></span>
              </c:forEach>
            </div>
          </c:if>

          <div class="content-body"><c:out value="${POST.content}" /></div>

          <c:if test="${not empty POST.groupId}">
            <form action="${ctx}/groupApply" method="post" style="margin-top:20px;">
              <input type="hidden" name="groupId" value="${POST.groupId}">
              <input type="hidden" name="postId" value="${POST.id}">
              <button type="submit" class="btn btn-primary" ${isOpen ? '' : 'disabled'}>연결된 모임 참가 신청</button>
            </form>
          </c:if>
        </c:otherwise>
      </c:choose>
    </article>

    <section class="card section">
      <h3 style="margin:0 0 12px;">댓글</h3>
      <form action="${ctx}/addComment" method="post" class="form-group">
        <c:if test="${not empty POST}">
          <input type="hidden" name="postId" value="${POST.id}">
        </c:if>
        <textarea name="content" rows="3" placeholder="참가 문의나 인사를 남겨보세요." required></textarea>
        <div style="margin-top:10px; display:flex; justify-content:flex-end;">
          <button type="submit" class="btn btn-sm btn-primary">댓글 등록</button>
        </div>
      </form>

      <c:choose>
        <c:when test="${empty COMMENTS}">
          <p class="muted">아직 댓글이 없습니다.</p>
        </c:when>
        <c:otherwise>
          <c:forEach var="comment" items="${COMMENTS}">
            <c:set var="isOwner" value="${currentUserId gt 0 and currentUserId eq comment.userId}" />
            <div class="comment-item">
              <div class="comment-head">
                <div>
                  <strong><c:out value="${comment.authorName}" /></strong>
                  <span class="muted" style="margin-left:8px;"><c:out value="${comment.createdAt}" /></span>
                </div>
                <c:if test="${isOwner}">
                  <form action="${ctx}/commentDelete" method="post" style="margin:0;">
                    <input type="hidden" name="commentId" value="${comment.id}">
                    <input type="hidden" name="postId" value="${not empty POST ? POST.id : ''}">
                    <button type="submit" class="btn btn-sm btn-danger">삭제</button>
                  </form>
                </c:if>
              </div>
              <p style="margin:8px 0 0; white-space:pre-wrap;"><c:out value="${comment.content}" /></p>
            </div>
          </c:forEach>
        </c:otherwise>
      </c:choose>
    </section>
  </main>
</body>
</html>