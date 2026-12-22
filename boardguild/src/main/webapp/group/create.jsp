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
  .btn-sm { padding: 7px 12px; font-size: 0.84rem; border-radius: 8px; }
  .grid-2 { display: grid; grid-template-columns: repeat(auto-fit, minmax(240px, 1fr)); gap: 12px; }
  .card {
    background: var(--surface); border: 1px solid var(--border);
    border-radius: var(--radius); padding: 22px; box-shadow: var(--shadow);
  }
  .form-wrap { max-width: 680px; margin: 24px auto; }
  .form-group { margin-bottom: 16px; }
  .form-group label { display: block; font-size: 0.9rem; font-weight: 700; margin-bottom: 6px; }
  .input, select, textarea {
    width: 100%; padding: 11px 13px; border-radius: 10px;
    border: 1px solid var(--border); background: #fff; color: var(--ink);
    font-size: 0.95rem; font-family: inherit;
  }
  textarea { min-height: 150px; resize: vertical; }
  .muted { color: var(--muted); font-size: 0.9rem; }
  .error-text { color: var(--danger); font-weight: 600; }
  </style>
</head>
<body>
  <%@ include file="../header.jsp" %>

  <main class="container">
    <section class="card form-wrap">
      <h2 style="margin:0 0 6px;">모임 생성</h2>
      <p class="muted" style="margin:0 0 20px;">정기 모임 길드 또는 단발성 파티 모임을 만들고 모집 글을 연결해 보세요.</p>

      <c:if test="${not empty ERROR}">
        <p class="error-text" style="margin-bottom:14px;"><c:out value="${ERROR}" /></p>
      </c:if>

      <form action="${ctx}/groupCreate" method="post">
        <div class="grid-2">
          <div class="form-group">
            <label for="groupType">모임 유형</label>
            <select id="groupType" name="groupType">
              <option value="GUILD" ${param.groupType eq 'PARTY' ? '' : 'selected'}>길드 (정기 모임)</option>
              <option value="PARTY" ${param.groupType eq 'PARTY' ? 'selected' : ''}>파티 (단발 모임)</option>
            </select>
          </div>
          <div class="form-group">
            <label for="maxMembers">최대 인원</label>
            <input id="maxMembers" class="input" type="number" name="maxMembers" min="2" max="100"
                   value="${not empty param.maxMembers ? param.maxMembers : 4}" required>
          </div>
        </div>

        <div class="form-group">
          <label for="name">모임 이름</label>
          <input id="name" class="input" type="text" name="name" value="${param.name}"
                 placeholder="예: 홍대 주말 전략보드게임 길드" required>
        </div>

        <div class="form-group">
          <label for="region">활동 지역</label>
          <input id="region" class="input" type="text" name="region" value="${param.region}"
                 placeholder="예: 홍대, 강남, 온라인">
        </div>

        <div class="form-group">
          <label for="description">모임 소개</label>
          <textarea id="description" name="description" rows="6"
                    placeholder="선호 장르, 진행 주기, 초보자 환영 여부 등을 적어주세요."><c:out value="${param.description}" /></textarea>
        </div>

        <div style="display:flex; gap:10px; justify-content:flex-end;">
          <a class="btn" href="${ctx}/index">취소</a>
          <button type="submit" class="btn btn-primary">모임 만들기</button>
        </div>
      </form>
    </section>
  </main>
</body>
</html>