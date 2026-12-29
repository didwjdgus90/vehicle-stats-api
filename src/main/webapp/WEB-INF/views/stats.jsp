<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="ko_KR"/>
<!doctype html>
<html lang="ko">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>자동차 등록 통계 | 용도별 조회</title>
<style>
*{box-sizing:border-box}
body{margin:0;background:#f1f5fa;color:#132d50;font:16px/1.5 "Malgun Gothic",sans-serif}
header{background:#102d55;color:white}
main,.bar{width:min(880px,93%);margin:auto}
.bar,.result{display:flex;align-items:center;justify-content:space-between;gap:8px;flex-wrap:wrap}
.bar{height:54px;font-size:15px}
.bar b{display:flex;align-items:center;gap:10px}
svg{width:23px;height:24px}
.bar span{font-size:13px;color:#b4dcff}
h1{font-size:28px;letter-spacing:-1.2px;margin:20px 0 16px}
form,section{background:white;border:1px solid #d4e0ef;border-radius:12px;padding:18px 22px}
form{display:grid;grid-template-columns:repeat(3,minmax(0,1fr)) 106px;gap:15px;align-items:end}
input,button{font:inherit;width:100%;height:42px;padding:0 12px;border-radius:6px}
input{display:block;color:#132d50;border:1px solid #b4c5dd;margin-top:6px}
label{font-size:15px;font-weight:bold}input{font-weight:normal;font-size:17px}
button{background:#135ad8;border:0;color:#fff;font-weight:bold;cursor:pointer}
button:hover{background:#0f43a2}
section{margin:16px 0}
.result{margin-bottom:12px}
h2{font-size:18px;margin:0}
strong{color:#155cc9;font-size:24px;font-variant-numeric:tabular-nums}
table{border-collapse:collapse;width:100%;font-size:17px}
th,td{text-align:left;padding:10px 16px;border-bottom:1px solid #dfe6f1}
th{color:#38506c;background:#edf4fc;font-size:15px}
th:last-child,td:last-child{text-align:right;font-variant-numeric:tabular-nums}
td:last-child{font-weight:bold}
p{margin:7px 0 0}
.error{border-left:5px solid #d45b30}.error h2{color:#9b3410}
.empty{border-left:5px solid #236bc8}
footer{font-size:14px;color:#48617e;margin-bottom:20px}
a{color:#104eaf}
@media(max-width:640px){form{grid-template-columns:1fr 1fr;gap:12px}section,form{padding:14px}h1{font-size:23px}strong{font-size:21px}.bar{font-size:14px}}
</style>
</head>
<body>
<header><div class="bar"><b><svg aria-hidden="true" viewBox="0 0 24 24" fill="#87d8ff"><rect x="1" y="13" width="5" height="9"/><rect x="9" y="7" width="5" height="15"/><rect x="17" y="2" width="5" height="20"/></svg>자동차 등록 통계</b><span>실습용 표본 데이터</span></div></header>
<main>
<h1>용도별 등록 대수 조회</h1>
<form method="get">
<label>기준년월<input name="ym" inputmode="numeric" placeholder="202602" value="<c:out value='${ym}'/>"></label>
<label>지역<input name="region" list="regions" value="<c:out value='${region}'/>"></label>
<datalist id="regions"><option value="서울"><option value="예시지역"></datalist>
<label>차종<input name="type" list="types" value="<c:out value='${type}'/>"></label>
<datalist id="types"><option value="승용"><option value="예시차종"></datalist>
<button type="submit">조회</button>
</form>
<c:choose>
  <c:when test="${status == 400}">
    <section class="error" role="alert"><h2>조회 조건을 확인해 주세요.</h2>
    <p>기준년월은 202602처럼 연도와 월(01~12)을 붙여 적고, 지역과 차종도 입력해 주세요.</p></section>
  </c:when>
  <c:when test="${status == 404}">
    <section class="error" role="alert"><h2>등록되지 않은 지역 또는 차종입니다.</h2>
    <p>입력란의 목록에서 이름을 골라 주세요. 예를 들어 서울시는 ‘서울’로 등록돼 있습니다.</p></section>
  </c:when>
  <c:when test="${empty rows}">
    <section class="empty"><h2>해당 월의 등록 통계가 없습니다.</h2>
    <p>지역과 차종은 확인됐습니다. 기준년월을 바꿔 조회해 주세요.</p></section>
  </c:when>
  <c:otherwise>
    <section>
      <div class="result"><h2><c:out value="${region}"/> · <c:out value="${type}"/></h2>
      <strong>합계 <fmt:formatNumber value="${sum}"/>대</strong></div>
      <table aria-label="용도별 등록 대수">
        <thead><tr><th scope="col">용도</th><th scope="col">등록 대수 (대)</th></tr></thead>
        <tbody><c:forEach items="${rows}" var="row">
          <tr><td><c:out value="${row.name}"/></td><td><fmt:formatNumber value="${row.count}"/></td></tr>
        </c:forEach></tbody>
      </table>
    </section>
  </c:otherwise>
</c:choose>
<footer><a href="?ym=202602&amp;region=서울&amp;type=승용">예시로 돌아가기</a>　2026년 2월 서울 승용차 기준</footer>
</main>
</body>
</html>
