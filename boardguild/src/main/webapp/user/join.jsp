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
  .hero {
    margin-top: 24px; padding: 32px; border-radius: 20px;
    background: linear-gradient(135deg, #1b3f36 0%, #265c4f 65%, #3a6b5c 100%);
    color: #fff; box-shadow: var(--shadow); display: grid; gap: 14px;
  }
  .hero-tag {
    display: inline-block; width: fit-content; padding: 5px 12px; border-radius: 999px;
    background: rgba(255, 255, 255, 0.16); font-size: 0.82rem; font-weight: 600;
  }
  .hero h1 { margin: 0; font-size: clamp(1.6rem, 3vw, 2.2rem); letter-spacing: -0.03em; }
  .hero p { margin: 0; color: rgba(255, 255, 255, 0.88); max-width: 640px; }
  .hero-actions { display: flex; gap: 10px; flex-wrap: wrap; margin-top: 6px; }
  .section { margin-top: 32px; }
  .section-head { display: flex; align-items: baseline; justify-content: space-between; gap: 12px; margin-bottom: 14px; flex-wrap: wrap; }
  .section-head h2 { margin: 0; font-size: 1.25rem; letter-spacing: -0.02em; }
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
  .chips { display: flex; flex-wrap: wrap; gap: 6px; margin-top: 12px; }
  .chip {
    padding: 5px 11px; border-radius: 999px; border: 1px solid var(--border);
    background: var(--surface-2); font-size: 0.82rem; font-weight: 600; cursor: pointer;
  }
  .chip.active { background: var(--primary); color: #fff; border-color: var(--primary); }
  .auth-wrap { max-width: 440px; margin: 48px auto; }
  .form-group { margin-bottom: 14px; }
  .form-group label { display: block; font-size: 0.88rem; font-weight: 600; margin-bottom: 6px; }
  .input, select, textarea {
    width: 100%; padding: 11px 13px; border-radius: 10px;
    border: 1px solid var(--border); background: #fff; color: var(--ink);
    font-size: 0.95rem; font-family: inherit;
  }
  .status-box { text-align: center; padding: 36px 24px; }
  .status-msg { font-size: 1.05rem; font-weight: 600; margin: 12px 0 20px; }
  .error-text { color: var(--danger); }
  .meta-row { display: flex; flex-wrap: wrap; gap: 12px; font-size: 0.86rem; color: var(--muted); margin-top: 10px; }
  .progress-bar { height: 7px; border-radius: 999px; background: var(--surface-2); overflow: hidden; margin-top: 10px; }
  .progress-fill { height: 100%; background: var(--primary); border-radius: 999px; }
</style>
</head>
<body>
<%@ include file="../header.jsp" %>
  <main class="container">
    <section class="card auth-wrap">
      <h2 style="margin:0 0 6px;">회원가입</h2>
      <form action="${ctx}/join" method="post">
        <div class="form-group">
          <label for="email">이메일</label>
          <input id="email" class="input" type="email" name="email" placeholder="player@boardmerc.kr" required>
        </div>
        <div class="form-group">
          <label for="name">이름</label>
          <input id="name" class="input" type="text" name="name" placeholder="주사위장인" required>
        </div>
        <div class="form-group">
          <label for="region">활동 지역</label>
          <input id="region" class="input" type="text" name="region" placeholder="강남, 홍대, 도봉 등">
        </div>
        <div class="form-group">
          <label for="pwd">비밀번호</label>
          <input id="pwd" class="input" type="password" name="pwd" placeholder="8자 이상 권장" required>
        </div>
        <button class="btn btn-primary" style="width:100%;" type="submit">가입하기</button>
      </form>
    </section>
  </main>
</body>
</html>