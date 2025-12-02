package com.jspanalysis.renderer;

import java.io.*;
import java.util.regex.*;

/**
 * JSP 파일을 렌더링 가능한 HTML로 변환하는 클래스
 * JSP의 동적 부분을 제거하고 정적 HTML 구조만 추출합니다.
 */
public class JspRenderer {

    /**
     * JSP 파일을 읽어서 렌더링 가능한 HTML로 변환
     *
     * @param jspFile JSP 파일
     * @return 렌더링된 HTML 문자열
     * @throws IOException 파일 읽기 오류
     */
    public String renderToHtml(File jspFile) throws IOException {
        StringBuilder html = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(jspFile), "UTF-8"))) {

            String line;
            StringBuilder fullContent = new StringBuilder();

            while ((line = reader.readLine()) != null) {
                fullContent.append(line).append("\n");
            }

            String content = fullContent.toString();

            // JSP 요소들을 처리
            content = processJspContent(content);

            html.append(content);
        }

        return html.toString();
    }

    /**
     * JSP 컨텐츠를 처리하여 HTML로 변환
     */
    private String processJspContent(String content) {
        // 1. JSP 주석 제거
        content = removeJspComments(content);

        // 2. JSP 지시자 처리
        content = processDirectives(content);

        // 3. 스크립틀릿, 표현식, 선언부 제거 (내용을 비움)
        content = removeScriptlets(content);
        content = removeExpressions(content);
        content = removeDeclarations(content);

        // 4. EL 표현식을 값으로 대체 (여기서는 간단히 "[EL]")
        content = replaceElExpressions(content);

        // 5. JSTL 태그를 HTML 태그로 변환
        content = convertJstlTags(content);

        // 6. JSP 액션 태그 처리
        content = processJspActions(content);

        return content;
    }

    /**
     * JSP 주석 제거
     */
    private String removeJspComments(String content) {
        return content.replaceAll("(?s)<%--.*?--%>", "");
    }

    /**
     * JSP 지시자 처리
     */
    private String processDirectives(String content) {
        // page, include, taglib 지시자를 모두 제거
        content = content.replaceAll("<%@\\s*page[^%>]*%>", "");
        content = content.replaceAll("<%@\\s*include[^%>]*%>", "<!-- Included File -->");
        content = content.replaceAll("<%@\\s*taglib[^%>]*%>", "");
        return content;
    }

    /**
     * 스크립틀릿 제거
     */
    private String removeScriptlets(String content) {
        return content.replaceAll("(?s)<%((?!@|=).)*?%>", "");
    }

    /**
     * 표현식을 의미 있는 텍스트로 변환
     */
    private String removeExpressions(String content) {
        // <%= variable %> → <span class="jsp-expression">variable</span>
        Pattern pattern = Pattern.compile("<%=\\s*(.+?)\\s*%>");
        Matcher matcher = pattern.matcher(content);
        StringBuffer sb = new StringBuffer();

        while (matcher.find()) {
            String expression = matcher.group(1).trim();
            // Java 코드를 간단히 정리 (new Date() → Date, request.getParameter("x") → x)
            expression = simplifyExpression(expression);
            matcher.appendReplacement(sb, "<span class=\"jsp-expression\" style=\"color: #0066cc; font-weight: bold;\">" + escapeHtml(expression) + "</span>");
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    /**
     * Java 표현식을 간단히 정리
     */
    private String simplifyExpression(String expr) {
        // request.getParameter("userId") → userId
        Pattern paramPattern = Pattern.compile("request\\.getParameter\\(\"([^\"]+)\"\\)");
        Matcher m = paramPattern.matcher(expr);
        if (m.find()) {
            return m.group(1);
        }

        // new java.util.Date() → 현재시간
        if (expr.contains("new") && expr.contains("Date")) {
            return "현재시간";
        }

        return expr;
    }

    /**
     * 선언부 제거
     */
    private String removeDeclarations(String content) {
        return content.replaceAll("(?s)<!%.*?%>", "");
    }

    /**
     * EL 표현식을 의미 있게 표시
     */
    private String replaceElExpressions(String content) {
        // ${variable} → <span class="el-expression">variable</span>
        Pattern pattern = Pattern.compile("\\$\\{(.+?)\\}");
        Matcher matcher = pattern.matcher(content);
        StringBuffer sb = new StringBuffer();

        while (matcher.find()) {
            String expression = matcher.group(1).trim();
            matcher.appendReplacement(sb, "<span class=\"el-expression\" style=\"color: #009900; font-weight: bold;\">" + escapeHtml(expression) + "</span>");
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    /**
     * JSTL 태그를 의미 있는 HTML로 변환
     */
    private String convertJstlTags(String content) {
        // c:if test="${condition}" → 조건 정보 유지
        Pattern ifPattern = Pattern.compile("<c:if\\s+test=\"\\$\\{([^}]+)\\}\"[^>]*>");
        Matcher ifMatcher = ifPattern.matcher(content);
        StringBuffer sb = new StringBuffer();
        while (ifMatcher.find()) {
            String condition = ifMatcher.group(1);
            ifMatcher.appendReplacement(sb, "<div class=\"jstl-if\" style=\"border-left: 3px solid #ff9900; padding-left: 10px; margin: 5px 0;\"><small style=\"color: #ff9900;\">▼ 조건: " + escapeHtml(condition) + "</small><br>");
        }
        ifMatcher.appendTail(sb);
        content = sb.toString();
        content = content.replaceAll("</c:if>", "</div>");

        // c:forEach var="item" items="${list}" → 반복 정보 유지
        Pattern forEachPattern = Pattern.compile("<c:forEach\\s+var=\"([^\"]+)\"\\s+items=\"\\$\\{([^}]+)\\}\"[^>]*>");
        Matcher forEachMatcher = forEachPattern.matcher(content);
        sb = new StringBuffer();
        while (forEachMatcher.find()) {
            String varName = forEachMatcher.group(1);
            String items = forEachMatcher.group(2);
            forEachMatcher.appendReplacement(sb, "<div class=\"jstl-foreach\" style=\"border-left: 3px solid #0099cc; padding-left: 10px; margin: 5px 0;\"><small style=\"color: #0099cc;\">▼ 반복: " + escapeHtml(varName) + " in " + escapeHtml(items) + "</small><br>");
        }
        forEachMatcher.appendTail(sb);
        content = sb.toString();
        content = content.replaceAll("</c:forEach>", "</div>");

        // c:out value="${var}" → 변수 출력
        Pattern outPattern = Pattern.compile("<c:out\\s+value=\"\\$\\{([^}]+)\\}\"[^>]*/?>");
        Matcher outMatcher = outPattern.matcher(content);
        sb = new StringBuffer();
        while (outMatcher.find()) {
            String value = outMatcher.group(1);
            outMatcher.appendReplacement(sb, "<span class=\"jstl-out\" style=\"color: #009900; font-weight: bold;\">" + escapeHtml(value) + "</span>");
        }
        outMatcher.appendTail(sb);
        content = sb.toString();

        // c:choose, c:when, c:otherwise
        Pattern whenPattern = Pattern.compile("<c:when\\s+test=\"\\$\\{([^}]+)\\}\"[^>]*>");
        Matcher whenMatcher = whenPattern.matcher(content);
        sb = new StringBuffer();
        while (whenMatcher.find()) {
            String condition = whenMatcher.group(1);
            whenMatcher.appendReplacement(sb, "<div class=\"jstl-when\" style=\"border-left: 3px solid #cc00cc; padding-left: 10px; margin: 5px 0;\"><small style=\"color: #cc00cc;\">▼ 경우: " + escapeHtml(condition) + "</small><br>");
        }
        whenMatcher.appendTail(sb);
        content = sb.toString();

        content = content.replaceAll("<c:choose>", "<div class=\"jstl-choose\" style=\"margin: 10px 0;\">");
        content = content.replaceAll("</c:choose>", "</div>");
        content = content.replaceAll("</c:when>", "</div>");
        content = content.replaceAll("<c:otherwise>", "<div class=\"jstl-otherwise\" style=\"border-left: 3px solid #999; padding-left: 10px; margin: 5px 0;\"><small style=\"color: #999;\">▼ 그 외</small><br>");
        content = content.replaceAll("</c:otherwise>", "</div>");

        // c:set -> 제거 (변수 설정은 화면에 표시 안됨)
        content = content.replaceAll("<c:set[^>]*>", "");

        // fmt:formatDate value="${date}" pattern="..." → 날짜 포맷 정보 유지
        Pattern fmtPattern = Pattern.compile("<fmt:formatDate\\s+value=\"\\$\\{([^}]+)\\}\"\\s+pattern=\"([^\"]+)\"[^>]*/?>");
        Matcher fmtMatcher = fmtPattern.matcher(content);
        sb = new StringBuffer();
        while (fmtMatcher.find()) {
            String value = fmtMatcher.group(1);
            String pattern = fmtMatcher.group(2);
            fmtMatcher.appendReplacement(sb, "<span class=\"fmt-date\" style=\"color: #6600cc; font-style: italic;\">[" + escapeHtml(value) + " (" + escapeHtml(pattern) + ")]</span>");
        }
        fmtMatcher.appendTail(sb);
        content = sb.toString();

        return content;
    }

    /**
     * JSP 액션 태그를 의미 있게 처리
     */
    private String processJspActions(String content) {
        // jsp:include page="..." → 인클루드 정보 표시
        Pattern includePattern = Pattern.compile("<jsp:include\\s+page=\"([^\"]+)\"[^>]*/?>");
        Matcher includeMatcher = includePattern.matcher(content);
        StringBuffer sb = new StringBuffer();
        while (includeMatcher.find()) {
            String page = includeMatcher.group(1);
            includeMatcher.appendReplacement(sb, "<div class=\"jsp-include\" style=\"background-color: #f0f0f0; padding: 10px; border: 1px dashed #999; margin: 5px 0;\"><small style=\"color: #666;\">📄 포함: " + escapeHtml(page) + "</small></div>");
        }
        includeMatcher.appendTail(sb);
        content = sb.toString();

        // jsp:getProperty name="bean" property="prop" → 빈 속성 표시
        Pattern getPropPattern = Pattern.compile("<jsp:getProperty\\s+name=\"([^\"]+)\"\\s+property=\"([^\"]+)\"[^>]*/?>");
        Matcher getPropMatcher = getPropPattern.matcher(content);
        sb = new StringBuffer();
        while (getPropMatcher.find()) {
            String beanName = getPropMatcher.group(1);
            String property = getPropMatcher.group(2);
            getPropMatcher.appendReplacement(sb, "<span class=\"jsp-property\" style=\"color: #cc6600; font-weight: bold;\">" + escapeHtml(beanName) + "." + escapeHtml(property) + "</span>");
        }
        getPropMatcher.appendTail(sb);
        content = sb.toString();

        // jsp:useBean -> 제거 (빈 생성은 화면에 표시 안됨)
        content = content.replaceAll("<jsp:useBean[^>]*>", "");
        content = content.replaceAll("<jsp:setProperty[^>]*>", "");

        // jsp:forward -> 제거 (페이지 전환은 화면에 표시 안됨)
        content = content.replaceAll("<jsp:forward[^>]*>", "");

        return content;
    }

    /**
     * HTML 이스케이프
     */
    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }

    /**
     * 렌더링된 HTML을 파일로 저장
     *
     * @param jspFile JSP 파일
     * @param outputFile 출력 HTML 파일
     * @throws IOException 파일 쓰기 오류
     */
    public void renderToHtmlFile(File jspFile, File outputFile) throws IOException {
        String html = renderToHtml(jspFile);

        // 완전한 HTML 문서로 래핑
        String completeHtml = wrapWithHtmlDocument(html, jspFile.getName());

        try (PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(outputFile), "UTF-8"))) {
            writer.write(completeHtml);
        }

        System.out.println("렌더링된 HTML 파일이 생성되었습니다: " + outputFile.getAbsolutePath());
    }

    /**
     * HTML을 완전한 HTML 문서로 래핑
     */
    private String wrapWithHtmlDocument(String content, String title) {
        // 이미 <!DOCTYPE html>이 있는지 확인
        if (content.trim().toLowerCase().startsWith("<!doctype html>") ||
            content.trim().toLowerCase().startsWith("<html")) {
            // 이미 완전한 HTML 문서인 경우 스타일만 추가
            return addRenderingStyles(content);
        }

        // 완전한 HTML 문서가 아닌 경우 래핑
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>\n");
        html.append("<html lang=\"ko\">\n");
        html.append("<head>\n");
        html.append("    <meta charset=\"UTF-8\">\n");
        html.append("    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n");
        html.append("    <title>").append(escapeHtml(title)).append(" - Rendered</title>\n");
        html.append("    ").append(getRenderingStyles()).append("\n");
        html.append("</head>\n");
        html.append("<body>\n");
        html.append(content);
        html.append("\n</body>\n");
        html.append("</html>");

        return html.toString();
    }

    /**
     * 기존 HTML에 렌더링 스타일 추가
     */
    private String addRenderingStyles(String html) {
        // <head> 태그를 찾아서 스타일 추가
        Pattern pattern = Pattern.compile("</head>", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(html);

        if (matcher.find()) {
            return matcher.replaceFirst(Matcher.quoteReplacement(getRenderingStyles() + "\n</head>"));
        }

        return html;
    }

    /**
     * 렌더링 스타일 반환
     */
    private String getRenderingStyles() {
        return "<style>\n" +
               "        .jsp-expression, .el-expression, .jstl-out, .fmt-date {\n" +
               "            font-family: 'Consolas', 'Monaco', monospace;\n" +
               "            font-size: 0.9em;\n" +
               "        }\n" +
               "        .jstl-foreach, .jstl-if, .jstl-choose {\n" +
               "            margin: 10px 0;\n" +
               "        }\n" +
               "        .jsp-include {\n" +
               "            background-color: #f5f5f5;\n" +
               "        }\n" +
               "    </style>";
    }
}
