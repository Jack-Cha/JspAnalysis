package com.jspanalysis.model;

/**
 * JSP 요소의 기본 타입을 정의하는 열거형
 */
public enum JspElement {
    PAGE_DIRECTIVE,      // <%@ page ... %>
    INCLUDE_DIRECTIVE,   // <%@ include ... %>
    TAGLIB_DIRECTIVE,    // <%@ taglib ... %>
    SCRIPTLET,           // <% ... %>
    EXPRESSION,          // <%= ... %>
    DECLARATION,         // <%! ... %>
    COMMENT,             // <%-- ... --%>
    JSP_ACTION,          // <jsp:... />
    EL_EXPRESSION,       // ${ ... }
    JSTL_TAG,            // <c:..., <fmt:... 등
    HTML_TAG,            // HTML 태그
    JAVA_IMPORT,         // import 구문
    JAVA_CODE            // 일반 Java 코드
}
