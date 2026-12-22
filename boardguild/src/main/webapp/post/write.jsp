<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="allKeywords" value="${fn:split('추리,퍼즐,전략,파티게임', ',')}" />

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
  .info-box {
    padding: 11px 13px; border-radius: 10px;
    border: 1px solid var(--border); background: var(--surface-2);
    font-size: 0.92rem; font-weight: 600; color: var(--ink);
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
    <section class="card auth-wrap" style="max-width:680px; margin:24px auto;">
      <h2 style="margin:0 0 6px;">모집글 작성</h2>
      <p class="muted" style="margin:0 0 20px;">보드게임 길드의 새로운 용병을 구하거나 단발성 파티의 용병을 구해보세요.</p>

      <c:if test="${not empty ERROR}">
        <p class="error-text" style="margin-bottom:14px;"><c:out value="${ERROR}" /></p>
      </c:if>

      <form action="${ctx}/postWrite" method="post">
        <div class="form-group">
          <label for="postType">모집 유형</label>
          <select id="postType" name="postType">
            <option value="PARTY_RECRUIT" ${param.postType eq 'GUILD_RECRUIT' ? '' : 'selected'}>단발성 파티</option>
            <option value="GUILD_RECRUIT" ${param.postType eq 'GUILD_RECRUIT' ? 'selected' : ''}>정기 모임 길드</option>
          </select>
        </div>

        <div class="grid-2" style="gap:12px;">
          <div class="form-group">
            <label for="groupId">연결 모임 (필수)</label>
            <select id="groupId" name="groupId" required>
              <option value="" data-max="" disabled ${empty param.groupId ? 'selected' : ''}>모임을 선택하세요</option>
              <c:forEach var="group" items="${GROUPS}">
                <option value="${group.id}" data-max="${group.maxMembers}" ${param.groupId eq group.id ? 'selected' : ''}>
                  <c:out value="${group.name}" /> (<c:out value="${group.maxMembers}" />명)
                </option>
              </c:forEach>
            </select>
            <c:if test="${empty GROUPS}">
              <p class="error-text" style="margin:6px 0 0; font-size:0.84rem;">
                먼저 <a href="${ctx}/groupCreate" style="text-decoration:underline;">모임을 생성</a>해 주세요.
              </p>
            </c:if>
          </div>
          <div class="form-group">
            <label>모집 정원</label>
            <div id="groupCapacityInfo" class="info-box">모임을 선택해 주세요.</div>
          </div>
        </div>

        <div class="form-group">
          <label for="title">제목</label>
          <input id="title" class="input" type="text" name="title" value="${param.title}" placeholder="예: 토요일 14시 홍대 4인팟 추리·퍼즐 용병 1명" required>
        </div>

        <div class="form-group">
          <label>키워드 선택 (다중 가능)</label>
          <div class="chips" style="margin-top:0;">
            <c:forEach var="kw" items="${allKeywords}">
              <label class="chip">
                <input type="checkbox" name="keywords" value="${kw}">
                <c:out value="${kw}" />
              </label>
            </c:forEach>
          </div>
        </div>

        <div class="form-group">
          <label for="content">내용</label>
          <textarea id="content" name="content" rows="7" placeholder="모임 일시, 장소, 난이도, 준비물 등을 적어주세요." required><c:out value="${param.content}" /></textarea>
        </div>

        <div style="display:flex; gap:10px; justify-content:flex-end;">
          <a class="btn" href="${ctx}/index">취소</a>
          <button type="submit" class="btn btn-primary">등록하기</button>
        </div>
      </form>
    </section>
  </main>

<script>
  (function () {
    const select = document.getElementById('groupId');
    const info = document.getElementById('groupCapacityInfo');
    if (!select || !info) return;

    function syncCapacity() {
      const opt = select.options[select.selectedIndex];
      const maxMembers = opt ? opt.getAttribute('data-max') : '';
      if (maxMembers) {
        info.textContent = '최대 ' + maxMembers + '명 (모임 정원 기준)';
      } else {
        info.textContent = '모임을 선택해 주세요.';
      }
    }

    select.addEventListener('change', syncCapacity);
    syncCapacity();
  })();
  </script>
</body>
</html>