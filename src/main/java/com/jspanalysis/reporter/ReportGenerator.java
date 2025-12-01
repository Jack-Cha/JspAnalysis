package com.jspanalysis.reporter;

import com.jspanalysis.model.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 분석 결과를 다양한 형식의 보고서로 생성하는 클래스
 */
public class ReportGenerator {

    /**
     * 콘솔 출력용 보고서 생성
     */
    public void generateConsoleReport(AnalysisResult result) {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("JSP 파일 분석 보고서");
        System.out.println("=".repeat(80));
        System.out.println("파일명: " + result.getFileName());
        System.out.println("전체 라인 수: " + result.getTotalLines());
        System.out.println("분석 일시: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        System.out.println("=".repeat(80));

        // 요소별 통계
        System.out.println("\n[ 요소별 통계 ]");
        System.out.println("-".repeat(80));
        Map<JspElement, Integer> counts = result.getElementCounts();
        if (counts.isEmpty()) {
            System.out.println("  발견된 JSP 요소가 없습니다.");
        } else {
            counts.entrySet().stream()
                .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                .forEach(entry -> {
                    System.out.printf("  %-25s : %3d 개\n",
                        getKoreanName(entry.getKey()), entry.getValue());
                });
        }

        // Import 목록
        System.out.println("\n[ Import 목록 ]");
        System.out.println("-".repeat(80));
        if (result.getImports().isEmpty()) {
            System.out.println("  Import가 없습니다.");
        } else {
            result.getImports().forEach(imp -> System.out.println("  " + imp));
        }

        // Taglib URI 목록
        System.out.println("\n[ Taglib URI 목록 ]");
        System.out.println("-".repeat(80));
        if (result.getTaglibUris().isEmpty()) {
            System.out.println("  Taglib이 없습니다.");
        } else {
            result.getTaglibUris().forEach(uri -> System.out.println("  " + uri));
        }

        // 보안 이슈
        System.out.println("\n[ 보안 이슈 ]");
        System.out.println("-".repeat(80));
        if (result.getSecurityIssues().isEmpty()) {
            System.out.println("  발견된 보안 이슈가 없습니다.");
        } else {
            result.getSecurityIssues().forEach(issue -> {
                System.out.println("  [경고] " + issue);
            });
        }

        // 상세 컴포넌트 목록
        System.out.println("\n[ 상세 컴포넌트 목록 ]");
        System.out.println("-".repeat(80));
        if (result.getComponents().isEmpty()) {
            System.out.println("  발견된 컴포넌트가 없습니다.");
        } else {
            result.getComponents().forEach(component -> {
                System.out.printf("  Line %4d | %-20s | %s\n",
                    component.getLineNumber(),
                    getKoreanName(component.getType()),
                    truncate(component.getContent(), 50));
            });
        }

        System.out.println("\n" + "=".repeat(80));
    }

    /**
     * HTML 형식의 보고서 파일 생성
     */
    public void generateHtmlReport(AnalysisResult result, File outputFile) throws IOException {
        try (PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(outputFile), "UTF-8"))) {

            writer.println("<!DOCTYPE html>");
            writer.println("<html lang='ko'>");
            writer.println("<head>");
            writer.println("    <meta charset='UTF-8'>");
            writer.println("    <meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            writer.println("    <title>JSP 분석 보고서 - " + result.getFileName() + "</title>");
            writer.println("    <style>");
            writer.println("        body { font-family: 'Malgun Gothic', Arial, sans-serif; margin: 20px; background-color: #f5f5f5; }");
            writer.println("        .container { max-width: 1200px; margin: 0 auto; background-color: white; padding: 30px; box-shadow: 0 0 10px rgba(0,0,0,0.1); }");
            writer.println("        h1 { color: #333; border-bottom: 3px solid #4CAF50; padding-bottom: 10px; }");
            writer.println("        h2 { color: #555; margin-top: 30px; border-bottom: 2px solid #ddd; padding-bottom: 5px; }");
            writer.println("        .info-box { background-color: #e8f5e9; padding: 15px; margin: 20px 0; border-left: 4px solid #4CAF50; }");
            writer.println("        .warning-box { background-color: #fff3e0; padding: 15px; margin: 20px 0; border-left: 4px solid #ff9800; }");
            writer.println("        table { width: 100%; border-collapse: collapse; margin: 20px 0; }");
            writer.println("        th, td { padding: 12px; text-align: left; border-bottom: 1px solid #ddd; }");
            writer.println("        th { background-color: #4CAF50; color: white; }");
            writer.println("        tr:hover { background-color: #f5f5f5; }");
            writer.println("        .security-issue { color: #d32f2f; font-weight: bold; }");
            writer.println("        .stat-card { display: inline-block; width: 200px; padding: 20px; margin: 10px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; border-radius: 10px; text-align: center; }");
            writer.println("        .stat-number { font-size: 36px; font-weight: bold; }");
            writer.println("        .stat-label { font-size: 14px; margin-top: 5px; }");
            writer.println("        code { background-color: #f4f4f4; padding: 2px 6px; border-radius: 3px; font-family: 'Consolas', monospace; }");
            writer.println("    </style>");
            writer.println("</head>");
            writer.println("<body>");
            writer.println("    <div class='container'>");

            // 헤더
            writer.println("        <h1>JSP 파일 분석 보고서</h1>");
            writer.println("        <div class='info-box'>");
            writer.println("            <strong>파일명:</strong> " + result.getFileName() + "<br>");
            writer.println("            <strong>전체 라인 수:</strong> " + result.getTotalLines() + "<br>");
            writer.println("            <strong>분석 일시:</strong> " +
                new SimpleDateFormat("yyyy년 MM월 dd일 HH:mm:ss").format(new Date()));
            writer.println("        </div>");

            // 통계 카드
            writer.println("        <h2>요약 통계</h2>");
            writer.println("        <div style='text-align: center;'>");
            writer.println("            <div class='stat-card'>");
            writer.println("                <div class='stat-number'>" + result.getTotalLines() + "</div>");
            writer.println("                <div class='stat-label'>전체 라인</div>");
            writer.println("            </div>");
            writer.println("            <div class='stat-card'>");
            writer.println("                <div class='stat-number'>" + result.getComponents().size() + "</div>");
            writer.println("                <div class='stat-label'>총 컴포넌트</div>");
            writer.println("            </div>");
            writer.println("            <div class='stat-card'>");
            writer.println("                <div class='stat-number'>" + result.getSecurityIssues().size() + "</div>");
            writer.println("                <div class='stat-label'>보안 이슈</div>");
            writer.println("            </div>");
            writer.println("        </div>");

            // 요소별 통계
            writer.println("        <h2>요소별 통계</h2>");
            writer.println("        <table>");
            writer.println("            <tr><th>요소 타입</th><th>개수</th></tr>");
            Map<JspElement, Integer> counts = result.getElementCounts();
            counts.entrySet().stream()
                .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                .forEach(entry -> {
                    writer.println("            <tr><td>" + getKoreanName(entry.getKey()) +
                        "</td><td>" + entry.getValue() + "</td></tr>");
                });
            writer.println("        </table>");

            // Import 목록
            writer.println("        <h2>Import 목록</h2>");
            if (result.getImports().isEmpty()) {
                writer.println("        <p>Import가 없습니다.</p>");
            } else {
                writer.println("        <ul>");
                result.getImports().forEach(imp ->
                    writer.println("            <li><code>" + imp + "</code></li>"));
                writer.println("        </ul>");
            }

            // Taglib URI
            writer.println("        <h2>Taglib URI 목록</h2>");
            if (result.getTaglibUris().isEmpty()) {
                writer.println("        <p>Taglib이 없습니다.</p>");
            } else {
                writer.println("        <ul>");
                result.getTaglibUris().forEach(uri ->
                    writer.println("            <li><code>" + uri + "</code></li>"));
                writer.println("        </ul>");
            }

            // 보안 이슈
            writer.println("        <h2>보안 이슈</h2>");
            if (result.getSecurityIssues().isEmpty()) {
                writer.println("        <p style='color: green;'>발견된 보안 이슈가 없습니다.</p>");
            } else {
                writer.println("        <div class='warning-box'>");
                result.getSecurityIssues().forEach(issue ->
                    writer.println("            <div class='security-issue'>⚠ " + issue + "</div>"));
                writer.println("        </div>");
            }

            // 상세 컴포넌트 목록
            writer.println("        <h2>상세 컴포넌트 목록</h2>");
            writer.println("        <table>");
            writer.println("            <tr><th>라인</th><th>타입</th><th>내용</th></tr>");
            result.getComponents().forEach(component -> {
                writer.println("            <tr>");
                writer.println("                <td>" + component.getLineNumber() + "</td>");
                writer.println("                <td>" + getKoreanName(component.getType()) + "</td>");
                writer.println("                <td><code>" + escapeHtml(component.getContent()) + "</code></td>");
                writer.println("            </tr>");
            });
            writer.println("        </table>");

            writer.println("    </div>");
            writer.println("</body>");
            writer.println("</html>");
        }

        System.out.println("\nHTML 보고서가 생성되었습니다: " + outputFile.getAbsolutePath());
    }

    /**
     * 텍스트 파일 형식의 보고서 생성
     */
    public void generateTextReport(AnalysisResult result, File outputFile) throws IOException {
        try (PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(outputFile), "UTF-8"))) {

            writer.println("=".repeat(80));
            writer.println("JSP 파일 분석 보고서");
            writer.println("=".repeat(80));
            writer.println("파일명: " + result.getFileName());
            writer.println("전체 라인 수: " + result.getTotalLines());
            writer.println("분석 일시: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            writer.println("=".repeat(80));

            // 요소별 통계
            writer.println("\n[ 요소별 통계 ]");
            writer.println("-".repeat(80));
            Map<JspElement, Integer> counts = result.getElementCounts();
            counts.entrySet().stream()
                .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                .forEach(entry -> {
                    writer.printf("  %-25s : %3d 개\n",
                        getKoreanName(entry.getKey()), entry.getValue());
                });

            // Import 목록
            writer.println("\n[ Import 목록 ]");
            writer.println("-".repeat(80));
            if (result.getImports().isEmpty()) {
                writer.println("  Import가 없습니다.");
            } else {
                result.getImports().forEach(imp -> writer.println("  " + imp));
            }

            // Taglib URI
            writer.println("\n[ Taglib URI 목록 ]");
            writer.println("-".repeat(80));
            if (result.getTaglibUris().isEmpty()) {
                writer.println("  Taglib이 없습니다.");
            } else {
                result.getTaglibUris().forEach(uri -> writer.println("  " + uri));
            }

            // 보안 이슈
            writer.println("\n[ 보안 이슈 ]");
            writer.println("-".repeat(80));
            if (result.getSecurityIssues().isEmpty()) {
                writer.println("  발견된 보안 이슈가 없습니다.");
            } else {
                result.getSecurityIssues().forEach(issue -> writer.println("  [경고] " + issue));
            }

            // 상세 컴포넌트 목록
            writer.println("\n[ 상세 컴포넌트 목록 ]");
            writer.println("-".repeat(80));
            result.getComponents().forEach(component -> {
                writer.printf("  Line %4d | %-20s | %s\n",
                    component.getLineNumber(),
                    getKoreanName(component.getType()),
                    component.getContent());
            });

            writer.println("\n" + "=".repeat(80));
        }

        System.out.println("텍스트 보고서가 생성되었습니다: " + outputFile.getAbsolutePath());
    }

    /**
     * JspElement를 한글 이름으로 변환
     */
    private String getKoreanName(JspElement element) {
        switch (element) {
            case PAGE_DIRECTIVE: return "Page 지시자";
            case INCLUDE_DIRECTIVE: return "Include 지시자";
            case TAGLIB_DIRECTIVE: return "Taglib 지시자";
            case SCRIPTLET: return "스크립틀릿";
            case EXPRESSION: return "표현식";
            case DECLARATION: return "선언";
            case COMMENT: return "주석";
            case JSP_ACTION: return "JSP 액션";
            case EL_EXPRESSION: return "EL 표현식";
            case JSTL_TAG: return "JSTL 태그";
            case HTML_TAG: return "HTML 태그";
            case JAVA_IMPORT: return "Java Import";
            case JAVA_CODE: return "Java 코드";
            default: return element.name();
        }
    }

    /**
     * HTML 이스케이프
     */
    private String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }

    /**
     * 문자열 자르기
     */
    private String truncate(String str, int maxLength) {
        if (str.length() <= maxLength) {
            return str;
        }
        return str.substring(0, maxLength) + "...";
    }
}
