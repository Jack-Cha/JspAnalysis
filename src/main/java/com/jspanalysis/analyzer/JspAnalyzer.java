package com.jspanalysis.analyzer;

import com.jspanalysis.model.*;
import com.jspanalysis.parser.JspParser;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * JSP 파일을 분석하여 보안 이슈 및 기타 정보를 추출하는 클래스
 */
public class JspAnalyzer {

    private JspParser parser;

    public JspAnalyzer() {
        this.parser = new JspParser();
    }

    /**
     * JSP 파일을 분석하여 AnalysisResult를 반환
     */
    public AnalysisResult analyze(File jspFile) throws IOException {
        AnalysisResult result = new AnalysisResult(jspFile.getName());

        // 전체 라인 수 계산
        result.setTotalLines(parser.countLines(jspFile));

        // JSP 파싱
        List<JspComponent> components = parser.parse(jspFile);

        // 컴포넌트 추가 및 분석
        for (JspComponent component : components) {
            result.addComponent(component);

            // 각 컴포넌트 타입별 추가 분석
            analyzeComponent(component, result);
        }

        return result;
    }

    /**
     * 개별 컴포넌트를 분석하여 추가 정보 추출
     */
    private void analyzeComponent(JspComponent component, AnalysisResult result) {
        switch (component.getType()) {
            case TAGLIB_DIRECTIVE:
                extractTaglibUri(component, result);
                break;

            case PAGE_DIRECTIVE:
                extractImports(component, result);
                break;

            case JAVA_IMPORT:
                result.addImport(component.getContent());
                break;

            case EXPRESSION:
            case EL_EXPRESSION:
                checkXssVulnerability(component, result);
                break;

            case SCRIPTLET:
                checkSqlInjectionVulnerability(component, result);
                checkXssVulnerability(component, result);
                extractImportsFromScriptlet(component, result);
                break;

            default:
                break;
        }
    }

    /**
     * Taglib URI 추출
     */
    private void extractTaglibUri(JspComponent component, AnalysisResult result) {
        Pattern uriPattern = Pattern.compile("uri\\s*=\\s*[\"']([^\"']+)[\"']");
        Matcher matcher = uriPattern.matcher(component.getContent());
        if (matcher.find()) {
            result.addTaglibUri(matcher.group(1));
        }
    }

    /**
     * Import 구문 추출
     */
    private void extractImports(JspComponent component, AnalysisResult result) {
        Pattern importPattern = Pattern.compile("import\\s*=\\s*[\"']([^\"']+)[\"']");
        Matcher matcher = importPattern.matcher(component.getContent());
        if (matcher.find()) {
            String imports = matcher.group(1);
            for (String imp : imports.split(",")) {
                result.addImport(imp.trim());
            }
        }
    }

    /**
     * 스크립틀릿에서 import 구문 추출
     */
    private void extractImportsFromScriptlet(JspComponent component, AnalysisResult result) {
        Pattern importPattern = Pattern.compile("import\\s+([\\w\\.\\*]+);");
        Matcher matcher = importPattern.matcher(component.getContent());
        while (matcher.find()) {
            result.addImport(matcher.group(1));
        }
    }

    /**
     * XSS 취약점 검사
     */
    private void checkXssVulnerability(JspComponent component, AnalysisResult result) {
        String content = component.getContent().toLowerCase();

        // 사용자 입력을 직접 출력하는 위험한 패턴 검사
        if (content.contains("request.getparameter") ||
            content.contains("request.getheader") ||
            content.contains("request.getattribute")) {

            // 인코딩 함수가 사용되지 않았는지 확인
            if (!content.contains("escapexml") &&
                !content.contains("escapehtml") &&
                !content.contains("fn:escapexml") &&
                !content.contains("<c:out")) {

                result.addSecurityIssue(
                    String.format("Line %d: 잠재적 XSS 취약점 - 사용자 입력이 인코딩 없이 출력됨: %s",
                        component.getLineNumber(),
                        truncate(component.getContent(), 50))
                );
            }
        }
    }

    /**
     * SQL Injection 취약점 검사
     */
    private void checkSqlInjectionVulnerability(JspComponent component, AnalysisResult result) {
        String content = component.getContent().toLowerCase();

        // SQL 쿼리 문자열 연결 패턴 검사
        if ((content.contains("select") || content.contains("insert") ||
             content.contains("update") || content.contains("delete")) &&
            (content.contains("request.getparameter") ||
             content.contains("request.getheader"))) {

            // PreparedStatement 사용 여부 확인
            if (!content.contains("preparedstatement") &&
                !content.contains("?")) {

                result.addSecurityIssue(
                    String.format("Line %d: 잠재적 SQL Injection 취약점 - 사용자 입력이 SQL 쿼리에 직접 사용됨: %s",
                        component.getLineNumber(),
                        truncate(component.getContent(), 50))
                );
            }
        }
    }

    /**
     * 문자열 자르기 유틸리티
     */
    private String truncate(String str, int maxLength) {
        if (str.length() <= maxLength) {
            return str;
        }
        return str.substring(0, maxLength) + "...";
    }
}
