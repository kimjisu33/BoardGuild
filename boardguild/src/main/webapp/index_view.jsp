<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="groupType" value="${not empty requestScope.GROUP_TYPE ? requestScope.GROUP_TYPE : param.type}" />
<c:if test="${groupType ne 'GUILD' and groupType ne 'PARTY'}">
  <c:set var="groupType" value="" />
</c:if>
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
  .search-bar {
    display: flex; gap: 8px; flex-wrap: wrap; align-items: center;
    background: var(--surface); border: 1px solid var(--border);
    border-radius: var(--radius); padding: 12px; margin-bottom: 14px;
    box-shadow: var(--shadow);
  }
  .search-input {
    flex: 1 1 220px; padding: 9px 12px; border-radius: 9px;
    border: 1px solid var(--border); background: #fff; color: var(--ink);
    font-size: 0.92rem; font-family: inherit;
  }
  .search-select {
    padding: 9px 12px; border-radius: 9px;
    border: 1px solid var(--border); background: #fff; color: var(--ink);
    font-size: 0.92rem; font-family: inherit;
  }
  .card {
    background: var(--surface); border: 1px solid var(--border);
    border-radius: var(--radius); padding: 22px; box-shadow: var(--shadow);
  }
  .card.is-closed { opacity: 0.78; }
  .card-top { display: flex; justify-content: space-between; align-items: center; gap: 8px; margin-bottom: 10px; }
  .pill { display: inline-flex; align-items: center; padding: 4px 10px; border-radius: 999px; font-size: 0.78rem; font-weight: 700; }
  .pill-guild { background: #e3f1ed; color: var(--primary); }
  .pill-party { background: var(--accent-soft); color: #9a5b10; }
  .pill-open { background: #e8f5e9; color: #256029; }
  .pill-closed { background: #f1f3f5; color: #5c626d; }
  .chips { display: flex; flex-wrap: wrap; gap: 6px; margin-top: 12px; }
  .chip {
    padding: 4px 10px; border-radius: 999px; border: 1px solid var(--border);
    background: var(--surface-2); font-size: 0.78rem; font-weight: 600;
  }
  .meta-row { display: flex; flex-wrap: wrap; gap: 12px; font-size: 0.88rem; color: var(--muted); margin-top: 10px; }
  .progress-wrap { margin-top: 12px; }
  .progress-head { display: flex; justify-content: space-between; font-size: 0.82rem; color: var(--muted); margin-bottom: 5px; }
  .progress-bar { height: 8px; border-radius: 999px; background: var(--surface-2); overflow: hidden; }
  .progress-fill { height: 100%; background: var(--primary); border-radius: 999px; transition: width 0.2s ease; }
  .progress-fill.full { background: var(--accent); }
  .card-actions { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; margin-top: 14px; }
  </style>
</head>
<body>
  <%@ include file="header.jsp" %>

  <main class="container">
    <c:if test="${not empty sessionScope.FLASH_MSG}">
      <div class="card" style="margin-bottom:14px; padding:12px 16px;">
        <c:out value="${sessionScope.FLASH_MSG}" />
      </div>
      <c:remove var="FLASH_MSG" scope="session" />
    </c:if>

    <section class="hero">
      <h1>이곳에서 보드게임을 함께 플레이할 동료들을 구하세요!</h1>
      <p>길드 : 정기 모임 / 파티 : 단발성 모임</p>
    </section>

    <section id="posts-section" class="section">
      <div class="section-head">
        <h2>모집 글</h2>
        <div style="display:flex; gap:6px; flex-wrap:wrap;">
          <c:url var="allUrl" value="/index">
            <c:if test="${not empty param.q}"><c:param name="q" value="${param.q}" /></c:if>
            <c:if test="${not empty param.keyword}"><c:param name="keyword" value="${param.keyword}" /></c:if>
          </c:url>
          <c:url var="guildUrl" value="/index">
            <c:param name="type" value="GUILD" />
            <c:if test="${not empty param.q}"><c:param name="q" value="${param.q}" /></c:if>
            <c:if test="${not empty param.keyword}"><c:param name="keyword" value="${param.keyword}" /></c:if>
          </c:url>
          <c:url var="partyUrl" value="/index">
            <c:param name="type" value="PARTY" />
            <c:if test="${not empty param.q}"><c:param name="q" value="${param.q}" /></c:if>
            <c:if test="${not empty param.keyword}"><c:param name="keyword" value="${param.keyword}" /></c:if>
          </c:url>
          <a class="btn btn-sm ${empty groupType ? 'btn-primary' : ''}" href="${allUrl}">전체</a>
          <a class="btn btn-sm ${groupType eq 'GUILD' ? 'btn-primary' : ''}" href="${guildUrl}">길드</a>
          <a class="btn btn-sm ${groupType eq 'PARTY' ? 'btn-primary' : ''}" href="${partyUrl}">파티</a>
        </div>
      </div>

      <form class="search-bar" action="${ctx}/index" method="get">
        <c:if test="${not empty groupType}">
          <input type="hidden" name="type" value="${groupType}">
        </c:if>
        <input class="search-input" type="text" name="q" value="${param.q}" placeholder="제목, 내용, 모임명, 작성자로 검색">
        <select class="search-select" name="keyword">
          <option value="">키워드 전체</option>
          <option value="추리" ${param.keyword eq '추리' ? 'selected' : ''}>#추리</option>
          <option value="퍼즐" ${param.keyword eq '퍼즐' ? 'selected' : ''}>#퍼즐</option>
          <option value="전략" ${param.keyword eq '전략' ? 'selected' : ''}>#전략</option>
          <option value="파티게임" ${param.keyword eq '파티게임' ? 'selected' : ''}>#파티게임</option>
        </select>
        <button type="submit" class="btn btn-sm btn-primary">검색</button>
        <c:if test="${not empty param.q or not empty param.keyword}">
          <c:url var="resetUrl" value="/index">
            <c:if test="${not empty groupType}"><c:param name="type" value="${groupType}" /></c:if>
          </c:url>
          <a class="btn btn-sm" href="${resetUrl}">초기화</a>
        </c:if>
      </form>

      <div class="grid-2">
        <c:choose>
          <c:when test="${empty POSTS}">
            <div class="card">
              <p class="muted" style="margin:0;">
                <c:choose>
                  <c:when test="${not empty param.q or not empty param.keyword}">
                    검색 조건에 맞는 모집 글이 없습니다.
                  </c:when>
                  <c:otherwise>
                    표시할 그룹 모집 글이 없습니다. 새 모집 글을 작성해 보세요.
                  </c:otherwise>
                </c:choose>
              </p>
            </div>
          </c:when>
          <c:otherwise>
            <c:forEach var="post" items="${POSTS}">
              <c:set var="isGuildPost" value="${post.postType eq 'GUILD_RECRUIT'}" />
              <c:set var="isOpen" value="${post.status eq 'OPEN'}" />
              <c:set var="filled" value="${not empty post.approvedCount ? post.approvedCount : 0}" />
              <c:set var="capacity" value="${not empty post.recruitSlots ? post.recruitSlots : 0}" />
              <c:set var="rate" value="${capacity gt 0 ? (filled * 100) / capacity : 0}" />
              <c:if test="${rate gt 100}"><c:set var="rate" value="100" /></c:if>

              <article class="card ${isOpen ? '' : 'is-closed'}">
                <div class="card-top">
                  <span class="pill ${isGuildPost ? 'pill-guild' : 'pill-party'}">
                    <c:choose>
                      <c:when test="${isGuildPost}">길드 모집</c:when>
                      <c:otherwise>파티 모집</c:otherwise>
                    </c:choose>
                  </span>
                  <span class="pill ${isOpen ? 'pill-open' : 'pill-closed'}">
                    <c:out value="${post.status}" />
                  </span>
                </div>

                <h3 style="margin:0 0 6px;">
                  <a href="${ctx}/detail?id=${post.id}">
                    <c:out value="${post.title}" />
                  </a>
                </h3>

                <c:if test="${not empty post.content}">
                  <p class="muted" style="margin:0 0 8px;">
                    <c:choose>
                      <c:when test="${fn:length(post.content) > 90}">
                        <c:out value="${fn:substring(post.content, 0, 90)}" />...
                      </c:when>
                      <c:otherwise>
                        <c:out value="${post.content}" />
                      </c:otherwise>
                    </c:choose>
                  </p>
                </c:if>

                <div class="meta-row">
                  <span>작성자: <c:out value="${not empty post.authorName ? post.authorName : '회원'}" /></span>
                  <span>모임: <c:out value="${not empty post.groupName ? post.groupName : '단발 모집'}" /></span>
                  <span>모집 정원: <c:out value="${capacity}" />명</span>
                </div>

                <c:if test="${not empty post.groupId and capacity gt 0}">
                  <div class="progress-wrap">
                    <div class="progress-head">
                      <span>모집 현황: <strong><c:out value="${filled}" /></strong> / <c:out value="${capacity}" />명</span>
                      <span><c:out value="${rate}" />%</span>
                    </div>
                    <div class="progress-bar">
                      <div class="progress-fill ${filled ge capacity ? 'full' : ''}" style="width:${rate}%;"></div>
                    </div>
                  </div>
                </c:if>

                <c:if test="${not empty post.keywords}">
                  <div class="chips">
                    <c:forEach var="kw" items="${post.keywords}">
                      <span class="chip">#<c:out value="${kw}" /></span>
                    </c:forEach>
                  </div>
                </c:if>

                <div class="card-actions">
                  <a class="btn btn-sm" href="${ctx}/detail?id=${post.id}">상세 보기</a>
                  <c:if test="${not empty post.groupId}">
                    <form action="${ctx}/groupApply" method="post" style="margin:0;">
                      <input type="hidden" name="groupId" value="${post.groupId}">
                      <button type="submit" class="btn btn-sm btn-primary" ${isOpen ? '' : 'disabled'}>참가 신청</button>
                    </form>
                  </c:if>
                </div>
              </article>
            </c:forEach>
          </c:otherwise>
        </c:choose>
      </div>
    </section>
  </main>
</body>
</html>