package com.jspanalysis.parser;

import com.jspanalysis.model.*;
import java.io.*;
import java.util.*;
import java.util.regex.*;

/**
 * JSP 파일을 파싱하여 각 요소를 추출하는 클래스
 */
public class JspParser {

    // 정규표현식 패턴들
    private static final Pattern PAGE_DIRECTIVE = Pattern.compile("<%@\\s*page\\s+([^%>]+)%>");
    private static final Pattern INCLUDE_DIRECTIVE = Pattern.compile("<%@\\s*include\\s+([^%>]+)%>");
    private static final Pattern TAGLIB_DIRECTIVE = Pattern.compile("<%@\\s*taglib\\s+([^%>]+)%>");
    private static final Pattern SCRIPTLET = Pattern.compile("<%\\s*([^@!=][^%>]*)%>");
    private static final Pattern EXPRESSION = Pattern.compile("<%=\\s*([^%>]+)%>");
    private static final Pattern DECLARATION = Pattern.compile("<%!\\s*([^%>]+)%>");
    private static final Pattern COMMENT = Pattern.compile("<%--\\s*([^-]*)\\s*--%>");
    private static final Pattern JSP_ACTION = Pattern.compile("<jsp:(\\w+)\\s*([^>]*)/?>");
    private static final Pattern EL_EXPRESSION = Pattern.compile("\\$\\{([^}]+)\\}");
    private static final Pattern JSTL_TAG = Pattern.compile("<(c|fmt|fn|sql|x):(\\w+)\\s*([^>]*)/?>");
    private static final Pattern IMPORT = Pattern.compile("import\\s+([\\w\\.\\*]+);");

    /**
     * JSP 파일을 파싱하여 컴포넌트 목록을 반환
     */
    public List<JspComponent> parse(File jspFile) throws IOException {
        List<JspComponent> components = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(jspFile), "UTF-8"))) {

            String line;
            int lineNumber = 0;
            StringBuilder multiLineContent = new StringBuilder();

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                multiLineContent.append(line).append("\n");

                // 각 패턴별로 매칭 확인
                components.addAll(parseLine(line, lineNumber));
            }

            // 전체 내용에서 멀티라인 패턴 검색
            String fullContent = multiLineContent.toString();
            components.addAll(parseMultiline(fullContent));
        }

        return components;
    }

    /**
     * 한 줄씩 파싱
     */
    private List<JspComponent> parseLine(String line, int lineNumber) {
        List<JspComponent> components = new ArrayList<>();

        // JSP 주석
        Matcher commentMatcher = COMMENT.matcher(line);
        while (commentMatcher.find()) {
            components.add(new JspComponent(JspElement.COMMENT,
                commentMatcher.group(1).trim(), lineNumber));
        }

        // Page 지시자
        Matcher pageMatcher = PAGE_DIRECTIVE.matcher(line);
        while (pageMatcher.find()) {
            components.add(new JspComponent(JspElement.PAGE_DIRECTIVE,
                pageMatcher.group(1).trim(), lineNumber));
        }

        // Include 지시자
        Matcher includeMatcher = INCLUDE_DIRECTIVE.matcher(line);
        while (includeMatcher.find()) {
            components.add(new JspComponent(JspElement.INCLUDE_DIRECTIVE,
                includeMatcher.group(1).trim(), lineNumber));
        }

        // Taglib 지시자
        Matcher taglibMatcher = TAGLIB_DIRECTIVE.matcher(line);
        while (taglibMatcher.find()) {
            components.add(new JspComponent(JspElement.TAGLIB_DIRECTIVE,
                taglibMatcher.group(1).trim(), lineNumber));
        }

        // 표현식 (Expression)
        Matcher expressionMatcher = EXPRESSION.matcher(line);
        while (expressionMatcher.find()) {
            components.add(new JspComponent(JspElement.EXPRESSION,
                expressionMatcher.group(1).trim(), lineNumber));
        }

        // 선언 (Declaration)
        Matcher declarationMatcher = DECLARATION.matcher(line);
        while (declarationMatcher.find()) {
            components.add(new JspComponent(JspElement.DECLARATION,
                declarationMatcher.group(1).trim(), lineNumber));
        }

        // 스크립틀릿
        Matcher scriptletMatcher = SCRIPTLET.matcher(line);
        while (scriptletMatcher.find()) {
            components.add(new JspComponent(JspElement.SCRIPTLET,
                scriptletMatcher.group(1).trim(), lineNumber));
        }

        // JSP 액션
        Matcher actionMatcher = JSP_ACTION.matcher(line);
        while (actionMatcher.find()) {
            components.add(new JspComponent(JspElement.JSP_ACTION,
                actionMatcher.group(1) + " " + actionMatcher.group(2).trim(), lineNumber));
        }

        // EL 표현식
        Matcher elMatcher = EL_EXPRESSION.matcher(line);
        while (elMatcher.find()) {
            components.add(new JspComponent(JspElement.EL_EXPRESSION,
                elMatcher.group(1).trim(), lineNumber));
        }

        // JSTL 태그
        Matcher jstlMatcher = JSTL_TAG.matcher(line);
        while (jstlMatcher.find()) {
            components.add(new JspComponent(JspElement.JSTL_TAG,
                jstlMatcher.group(1) + ":" + jstlMatcher.group(2) + " " +
                jstlMatcher.group(3).trim(), lineNumber));
        }

        // Import 구문
        Matcher importMatcher = IMPORT.matcher(line);
        while (importMatcher.find()) {
            components.add(new JspComponent(JspElement.JAVA_IMPORT,
                importMatcher.group(1).trim(), lineNumber));
        }

        return components;
    }

    /**
     * 멀티라인 패턴 파싱
     */
    private List<JspComponent> parseMultiline(String content) {
        List<JspComponent> components = new ArrayList<>();
        // 추가적인 멀티라인 패턴이 필요한 경우 여기에 구현
        return components;
    }

    /**
     * 파일의 전체 라인 수를 반환
     */
    public int countLines(File jspFile) throws IOException {
        int lines = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(jspFile))) {
            while (reader.readLine() != null) {
                lines++;
            }
        }
        return lines;
    }
}
