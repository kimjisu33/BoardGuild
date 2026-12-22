<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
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
  .section { margin-top: 28px; }
  .section-head { display: flex; align-items: baseline; justify-content: space-between; gap: 12px; margin-bottom: 14px; flex-wrap: wrap; }
  .muted { color: var(--muted); font-size: 0.9rem; }
  .grid-2 { display: grid; grid-template-columns: repeat(auto-fit, minmax(300px, 1fr)); gap: 16px; }
  .card {
    background: var(--surface); border: 1px solid var(--border);
    border-radius: var(--radius); padding: 20px; box-shadow: var(--shadow);
  }
  .card-top { display: flex; justify-content: space-between; align-items: center; gap: 8px; margin-bottom: 10px; }
  .pill { display: inline-flex; align-items: center; padding: 4px 10px; border-radius: 999px; font-size: 0.78rem; font-weight: 700; }
  .pill-guild { background: #e3f1ed; color: var(--primary); }
  .pill-party { background: var(--accent-soft); color: #9a5b10; }
  .pill-open { background: #e8f5e9; color: #256029; }
  .pill-closed { background: #f1f3f5; color: #5c626d; }
  .meta-row { display: flex; flex-wrap: wrap; gap: 12px; font-size: 0.86rem; color: var(--muted); margin-top: 10px; }
  .progress-wrap { margin-top: 12px; }
  .progress-head { display: flex; justify-content: space-between; font-size: 0.82rem; color: var(--muted); margin-bottom: 5px; }
  .progress-bar { height: 8px; border-radius: 999px; background: var(--surface-2); overflow: hidden; }
  .progress-fill { height: 100%; background: var(--primary); border-radius: 999px; transition: width 0.2s ease; }
  .progress-fill.full { background: var(--accent); }
  .actions { display: flex; gap: 8px; flex-wrap: wrap; margin-top: 14px; }
  .pending-box { margin-top: 14px; padding-top: 12px; border-top: 1px solid var(--border); }
  .pending-row {
    display: flex; align-items: center; justify-content: space-between; gap: 8px;
    padding: 8px 0; border-bottom: 1px dashed var(--border); font-size: 0.88rem;
  }
  .pending-row:last-child { border-bottom: none; }
  .form-group { margin-bottom: 10px; }
  .input, select, textarea {
    width: 100%; padding: 9px 11px; border-radius: 8px;
    border: 1px solid var(--border); background: #fff; color: var(--ink); font-family: inherit;
  }
  details { margin-top: 12px; border-top: 1px solid var(--border); padding-top: 12px; }
  summary { cursor: pointer; font-weight: 700; font-size: 0.9rem; color: var(--primary); }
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

    <div class="section-head">
      <div>
        <h1 style="margin:0;">마이페이지</h1>
        <p class="muted" style="margin:4px 0 0;"><c:out value="${sessionScope.USER.name}" />님의 모임 관리</p>
      </div>
      <a class="btn btn-primary" href="${ctx}/groupCreate">+ 새 모임 만들기</a>
    </div>

    <%-- 내가 만든 길드 --%>
    <section class="section">
      <div class="section-head">
        <h2>내가 만든 길드</h2>
        <span class="muted"><c:out value="${MY_GUILDS.size()}" />개</span>
      </div>
      <div class="grid-2">
        <c:choose>
          <c:when test="${empty MY_GUILDS}">
            <div class="card"><p class="muted" style="margin:0;">아직 만든 길드가 없습니다.</p></div>
          </c:when>
          <c:otherwise>
            <c:forEach var="g" items="${MY_GUILDS}">
              <c:set var="isOpen" value="${g.status eq 'OPEN'}" />
              <c:set var="rate" value="${g.maxMembers gt 0 ? (g.approvedCount * 100) / g.maxMembers : 0}" />
              <c:if test="${rate gt 100}"><c:set var="rate" value="100" /></c:if>
              <c:set var="pendingList" value="${PENDING_MEMBERS_BY_GROUP[g.id]}" />
              <article class="card">
                <div class="card-top">
                  <span class="pill pill-guild">길드</span>
                  <span class="pill ${isOpen ? 'pill-open' : 'pill-closed'}"><c:out value="${g.status}" /></span>
                </div>
                <h3 style="margin:0 0 6px;"><c:out value="${g.name}" /></h3>
                <p class="muted" style="margin:0;"><c:out value="${g.description}" /></p>
                <div class="meta-row">
                  <span>지역: <c:out value="${not empty g.region ? g.region : '-'}" /></span>
                </div>
                <div class="progress-wrap">
                  <div class="progress-head">
                    <span>모집 인원: <strong><c:out value="${g.approvedCount}" /></strong> / <c:out value="${g.maxMembers}" />명</span>
                    <span><c:out value="${rate}" />%</span>
                  </div>
                  <div class="progress-bar">
                    <div class="progress-fill ${g.approvedCount ge g.maxMembers ? 'full' : ''}" style="width:${rate}%;"></div>
                  </div>
                </div>

                <c:if test="${not empty pendingList}">
                  <div class="pending-box">
                    <div style="font-size:0.86rem; font-weight:700; margin-bottom:4px;">참가 대기 (<c:out value="${pendingList.size()}" />명)</div>
                    <c:forEach var="m" items="${pendingList}">
                      <div class="pending-row">
                        <span><strong><c:out value="${m.userName}" /></strong></span>
                        <div style="display:flex; gap:6px;">
                          <form action="${ctx}/groupMemberApprove" method="post" style="margin:0;">
                            <input type="hidden" name="groupId" value="${g.id}">
                            <input type="hidden" name="userId" value="${m.userId}">
                            <input type="hidden" name="action" value="APPROVE">
                            <button type="submit" class="btn btn-sm btn-primary">승인</button>
                          </form>
                          <form action="${ctx}/groupMemberApprove" method="post" style="margin:0;">
                            <input type="hidden" name="groupId" value="${g.id}">
                            <input type="hidden" name="userId" value="${m.userId}">
                            <input type="hidden" name="action" value="REJECT">
                            <button type="submit" class="btn btn-sm btn-danger">거절</button>
                          </form>
                        </div>
                      </div>
                    </c:forEach>
                  </div>
                </c:if>

                <div class="actions">
                  <c:if test="${isOpen}">
                    <form action="${ctx}/groupComplete" method="post" style="margin:0;">
                      <input type="hidden" name="groupId" value="${g.id}">
                      <button type="submit" class="btn btn-sm btn-accent">완료 처리</button>
                    </form>
                  </c:if>
                  <form action="${ctx}/groupDelete" method="post" style="margin:0;" onsubmit="return confirm('이 길드를 삭제할까요?');">
                    <input type="hidden" name="groupId" value="${g.id}">
                    <button type="submit" class="btn btn-sm btn-danger">삭제</button>
                  </form>
                </div>
                <details>
                  <summary>수정</summary>
                  <form action="${ctx}/groupUpdate" method="post" style="margin-top:10px;">
                    <input type="hidden" name="groupId" value="${g.id}">
                    <div class="form-group">
                      <select name="groupType">
                        <option value="GUILD" ${g.groupType eq 'GUILD' ? 'selected' : ''}>길드</option>
                        <option value="PARTY" ${g.groupType eq 'PARTY' ? 'selected' : ''}>파티</option>
                      </select>
                    </div>
                    <div class="form-group">
                      <input class="input" type="text" name="name" value="${g.name}" required>
                    </div>
                    <div class="form-group">
                      <input class="input" type="text" name="region" value="${g.region}" placeholder="활동 지역">
                    </div>
                    <div class="form-group">
                      <input class="input" type="number" name="maxMembers" min="2" max="100" value="${g.maxMembers}" required>
                    </div>
                    <div class="form-group">
                      <textarea name="description" rows="3" placeholder="모임 소개"><c:out value="${g.description}" /></textarea>
                    </div>
                    <button type="submit" class="btn btn-sm btn-primary">저장</button>
                  </form>
                </details>
              </article>
            </c:forEach>
          </c:otherwise>
        </c:choose>
      </div>
    </section>

    <%-- 내가 만든 파티 --%>
    <section class="section">
      <div class="section-head">
        <h2>내가 만든 파티</h2>
        <span class="muted"><c:out value="${MY_PARTIES.size()}" />개</span>
      </div>
      <div class="grid-2">
        <c:choose>
          <c:when test="${empty MY_PARTIES}">
            <div class="card"><p class="muted" style="margin:0;">아직 만든 파티가 없습니다.</p></div>
          </c:when>
          <c:otherwise>
            <c:forEach var="g" items="${MY_PARTIES}">
              <c:set var="isOpen" value="${g.status eq 'OPEN'}" />
              <c:set var="rate" value="${g.maxMembers gt 0 ? (g.approvedCount * 100) / g.maxMembers : 0}" />
              <c:if test="${rate gt 100}"><c:set var="rate" value="100" /></c:if>
              <c:set var="pendingList" value="${PENDING_MEMBERS_BY_GROUP[g.id]}" />
              <article class="card">
                <div class="card-top">
                  <span class="pill pill-party">파티</span>
                  <span class="pill ${isOpen ? 'pill-open' : 'pill-closed'}"><c:out value="${g.status}" /></span>
                </div>
                <h3 style="margin:0 0 6px;"><c:out value="${g.name}" /></h3>
                <p class="muted" style="margin:0;"><c:out value="${g.description}" /></p>
                <div class="meta-row">
                  <span>지역: <c:out value="${not empty g.region ? g.region : '-'}" /></span>
                </div>
                <div class="progress-wrap">
                  <div class="progress-head">
                    <span>모집 인원: <strong><c:out value="${g.approvedCount}" /></strong> / <c:out value="${g.maxMembers}" />명</span>
                    <span><c:out value="${rate}" />%</span>
                  </div>
                  <div class="progress-bar">
                    <div class="progress-fill ${g.approvedCount ge g.maxMembers ? 'full' : ''}" style="width:${rate}%;"></div>
                  </div>
                </div>

                <c:if test="${not empty pendingList}">
                  <div class="pending-box">
                    <div style="font-size:0.86rem; font-weight:700; margin-bottom:4px;">참가 대기 (<c:out value="${pendingList.size()}" />명)</div>
                    <c:forEach var="m" items="${pendingList}">
                      <div class="pending-row">
                        <span><strong><c:out value="${m.userName}" /></strong></span>
                        <div style="display:flex; gap:6px;">
                          <form action="${ctx}/groupMemberApprove" method="post" style="margin:0;">
                            <input type="hidden" name="groupId" value="${g.id}">
                            <input type="hidden" name="userId" value="${m.userId}">
                            <input type="hidden" name="action" value="APPROVE">
                            <button type="submit" class="btn btn-sm btn-primary">승인</button>
                          </form>
                          <form action="${ctx}/groupMemberApprove" method="post" style="margin:0;">
                            <input type="hidden" name="groupId" value="${g.id}">
                            <input type="hidden" name="userId" value="${m.userId}">
                            <input type="hidden" name="action" value="REJECT">
                            <button type="submit" class="btn btn-sm btn-danger">거절</button>
                          </form>
                        </div>
                      </div>
                    </c:forEach>
                  </div>
                </c:if>

                <div class="actions">
                  <c:if test="${isOpen}">
                    <form action="${ctx}/groupComplete" method="post" style="margin:0;">
                      <input type="hidden" name="groupId" value="${g.id}">
                      <button type="submit" class="btn btn-sm btn-accent">완료 처리</button>
                    </form>
                  </c:if>
                  <form action="${ctx}/groupDelete" method="post" style="margin:0;" onsubmit="return confirm('이 파티를 삭제할까요?');">
                    <input type="hidden" name="groupId" value="${g.id}">
                    <button type="submit" class="btn btn-sm btn-danger">삭제</button>
                  </form>
                </div>
                <details>
                  <summary>수정</summary>
                  <form action="${ctx}/groupUpdate" method="post" style="margin-top:10px;">
                    <input type="hidden" name="groupId" value="${g.id}">
                    <div class="form-group">
                      <select name="groupType">
                        <option value="GUILD" ${g.groupType eq 'GUILD' ? 'selected' : ''}>길드</option>
                        <option value="PARTY" ${g.groupType eq 'PARTY' ? 'selected' : ''}>파티</option>
                      </select>
                    </div>
                    <div class="form-group">
                      <input class="input" type="text" name="name" value="${g.name}" required>
                    </div>
                    <div class="form-group">
                      <input class="input" type="text" name="region" value="${g.region}" placeholder="활동 지역">
                    </div>
                    <div class="form-group">
                      <input class="input" type="number" name="maxMembers" min="2" max="100" value="${g.maxMembers}" required>
                    </div>
                    <div class="form-group">
                      <textarea name="description" rows="3" placeholder="모임 소개"><c:out value="${g.description}" /></textarea>
                    </div>
                    <button type="submit" class="btn btn-sm btn-primary">저장</button>
                  </form>
                </details>
              </article>
            </c:forEach>
          </c:otherwise>
        </c:choose>
      </div>
    </section>

    <%-- 가입한 길드 / 파티 --%>
    <section class="section">
      <div class="section-head">
        <h2>가입한 길드</h2>
        <span class="muted"><c:out value="${JOINED_GUILDS.size()}" />개</span>
      </div>
      <div class="grid-2">
        <c:choose>
          <c:when test="${empty JOINED_GUILDS}">
            <div class="card"><p class="muted" style="margin:0;">아직 승인된 길드가 없습니다.</p></div>
          </c:when>
          <c:otherwise>
            <c:forEach var="g" items="${JOINED_GUILDS}">
              <c:set var="rate" value="${g.maxMembers gt 0 ? (g.approvedCount * 100) / g.maxMembers : 0}" />
              <c:if test="${rate gt 100}"><c:set var="rate" value="100" /></c:if>
              <article class="card">
                <div class="card-top">
                  <span class="pill pill-guild">길드</span>
                  <span class="pill ${g.status eq 'OPEN' ? 'pill-open' : 'pill-closed'}"><c:out value="${g.status}" /></span>
                </div>
                <h3 style="margin:0 0 6px;"><c:out value="${g.name}" /></h3>
                <p class="muted" style="margin:0;"><c:out value="${g.description}" /></p>
                <div class="meta-row">
                  <span>지역: <c:out value="${not empty g.region ? g.region : '-'}" /></span>
                </div>
                <div class="progress-wrap">
                  <div class="progress-head">
                    <span>모집 인원: <strong><c:out value="${g.approvedCount}" /></strong> / <c:out value="${g.maxMembers}" />명</span>
                    <span><c:out value="${rate}" />%</span>
                  </div>
                  <div class="progress-bar">
                    <div class="progress-fill ${g.approvedCount ge g.maxMembers ? 'full' : ''}" style="width:${rate}%;"></div>
                  </div>
                  <div class="actions">
					  <form action="${ctx}/groupLeave" method="post" style="margin:0;" onsubmit="return confirm('이 모임에서 탈퇴할까요?');">
					    <input type="hidden" name="groupId" value="${g.id}">
					    <button type="submit" class="btn btn-sm btn-danger">탈퇴하기</button>
					  </form>
					</div>
                </div>
              </article>
            </c:forEach>
          </c:otherwise>
        </c:choose>
      </div>
    </section>

    <section class="section">
      <div class="section-head">
        <h2>가입한 파티</h2>
        <span class="muted"><c:out value="${JOINED_PARTIES.size()}" />개</span>
      </div>
      <div class="grid-2">
        <c:choose>
          <c:when test="${empty JOINED_PARTIES}">
            <div class="card"><p class="muted" style="margin:0;">아직 승인된 파티가 없습니다.</p></div>
          </c:when>
          <c:otherwise>
            <c:forEach var="g" items="${JOINED_PARTIES}">
              <c:set var="rate" value="${g.maxMembers gt 0 ? (g.approvedCount * 100) / g.maxMembers : 0}" />
              <c:if test="${rate gt 100}"><c:set var="rate" value="100" /></c:if>
              <article class="card">
                <div class="card-top">
                  <span class="pill pill-party">파티</span>
                  <span class="pill ${g.status eq 'OPEN' ? 'pill-open' : 'pill-closed'}"><c:out value="${g.status}" /></span>
                </div>
                <h3 style="margin:0 0 6px;"><c:out value="${g.name}" /></h3>
                <p class="muted" style="margin:0;"><c:out value="${g.description}" /></p>
                <div class="meta-row">
                  <span>지역: <c:out value="${not empty g.region ? g.region : '-'}" /></span>
                </div>
                <div class="progress-wrap">
                  <div class="progress-head">
                    <span>모집 인원: <strong><c:out value="${g.approvedCount}" /></strong> / <c:out value="${g.maxMembers}" />명</span>
                    <span><c:out value="${rate}" />%</span>
                  </div>
                  <div class="progress-bar">
                    <div class="progress-fill ${g.approvedCount ge g.maxMembers ? 'full' : ''}" style="width:${rate}%;"></div>
                  </div>
                  <div class="actions">
					  <form action="${ctx}/groupLeave" method="post" style="margin:0;" onsubmit="return confirm('이 모임에서 탈퇴할까요?');">
					    <input type="hidden" name="groupId" value="${g.id}">
					    <button type="submit" class="btn btn-sm btn-danger">탈퇴하기</button>
					  </form>
					</div>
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