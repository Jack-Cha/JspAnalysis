<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.*, java.sql.*" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>샘플 JSP 페이지</title>
</head>
<body>
    <h1>JSP 분석 테스트 페이지</h1>

    <%-- 이것은 JSP 주석입니다 --%>

    <%
        // 스크립틀릿 - 사용자 정보 조회
        String userId = request.getParameter("userId");
        String userName = request.getParameter("userName");

        // 잠재적 SQL Injection 취약점 (보안 이슈로 감지되어야 함)
        String query = "SELECT * FROM users WHERE id = '" + userId + "'";

        int count = 0;
        List<String> items = new ArrayList<>();
        items.add("항목1");
        items.add("항목2");
        items.add("항목3");
    %>

    <%!
        // 선언부 - 메소드 정의
        public String formatDate(Date date) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            return sdf.format(date);
        }

        private int calculateTotal(int a, int b) {
            return a + b;
        }
    %>

    <div class="user-info">
        <h2>사용자 정보</h2>
        <!-- 잠재적 XSS 취약점 (보안 이슈로 감지되어야 함) -->
        <p>사용자 ID: <%= request.getParameter("userId") %></p>
        <p>사용자 이름: <%= userName %></p>
    </div>

    <div class="el-examples">
        <h2>EL 표현식 예제</h2>
        <p>세션 사용자: ${sessionScope.user.name}</p>
        <p>요청 파라미터: ${param.searchKeyword}</p>
        <!-- 잠재적 XSS 취약점 (EL에서도 감지되어야 함) -->
        <p>검색어: ${param.query}</p>
    </div>

    <div class="jstl-examples">
        <h2>JSTL 예제</h2>
        <c:forEach var="item" items="${items}">
            <c:out value="${item}" />
        </c:forEach>

        <c:if test="${not empty user}">
            <p>로그인된 사용자: <c:out value="${user.name}" /></p>
        </c:if>

        <c:choose>
            <c:when test="${user.role == 'admin'}">
                <p>관리자 권한</p>
            </c:when>
            <c:otherwise>
                <p>일반 사용자</p>
            </c:otherwise>
        </c:choose>

        <fmt:formatDate value="${now}" pattern="yyyy년 MM월 dd일" />
    </div>

    <div class="jsp-actions">
        <h2>JSP 액션 태그</h2>
        <jsp:include page="header.jsp" />
        <jsp:useBean id="userBean" class="com.example.UserBean" scope="session" />
        <jsp:setProperty name="userBean" property="*" />
        <jsp:getProperty name="userBean" property="name" />
    </div>

    <%
        // 더 많은 스크립틀릿 코드
        for (int i = 0; i < items.size(); i++) {
            out.println("<li>" + items.get(i) + "</li>");
        }
    %>

    <footer>
        <p>현재 시간: <%= new java.util.Date() %></p>
    </footer>
</body>
</html>
