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
            System.out.println("  Taglib URI가 없습니다.");
        } else {
            result.getTaglibUris().forEach(uri -> System.out.println("  " + uri));
        }

        System.out.println("\n" + "=".repeat(80));
    }

    /**
     * HTML 보고서 파일 생성
     */
    public void generateHtmlReport(AnalysisResult result) throws IOException {
        // out 디렉토리 생성
        File outDir = new File("out");
        if (!outDir.exists()) {
            outDir.mkdirs();
        }

        String baseName = getFileNameWithoutExtension(new File(result.getFileName()));
        File outputFile = new File(outDir, baseName + "_report.html");

        try (PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(outputFile), "UTF-8"))) {

            writer.println("<!DOCTYPE html>");
            writer.println("<html lang=\"ko\">");
            writer.println("<head>");
            writer.println("    <meta charset=\"UTF-8\">");
            writer.println("    <title>JSP 분석 보고서: " + escapeHtml(result.getFileName()) + "</title>");
            writer.println("    <style>");
            writer.println("        body { font-family: 'Malgun Gothic', sans-serif; margin: 20px; background-color: #f9f9f9; }");
            writer.println("        .container { max-width: 900px; margin: auto; background-color: #fff; padding: 20px; border-radius: 8px; box-shadow: 0 2px 5px rgba(0,0,0,0.1); }");
            writer.println("        h1, h2 { color: #333; border-bottom: 2px solid #eee; padding-bottom: 10px; }");
            writer.println("        table { width: 100%; border-collapse: collapse; margin-top: 20px; }");
            writer.println("        th, td { padding: 12px; text-align: left; border-bottom: 1px solid #ddd; }");
            writer.println("        th { background-color: #f2f2f2; }");
            writer.println("        .summary-table td:first-child { font-weight: bold; color: #555; }");
            writer.println("        .list { list-style-type: none; padding-left: 0; }");
            writer.println("        .list li { background-color: #fafafa; padding: 8px; border-radius: 4px; margin-bottom: 5px; }");
            writer.println("    </style>");
            writer.println("</head>");
            writer.println("<body>");
            writer.println("<div class=\"container\">");

            writer.println("<h1>JSP 파일 분석 보고서</h1>");
            writer.println("<table class=\"summary-table\">");
            writer.println("<tr><td>파일명</td><td>" + escapeHtml(result.getFileName()) + "</td></tr>");
            writer.println("<tr><td>전체 라인 수</td><td>" + result.getTotalLines() + "</td></tr>");
            writer.println("<tr><td>분석 일시</td><td>" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + "</td></tr>");
            writer.println("</table>");

            writer.println("<h2>요소별 통계</h2>");
            writer.println("<table>");
            writer.println("<tr><th>요소</th><th>개수</th></tr>");
            result.getElementCounts().entrySet().stream()
                .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                .forEach(entry -> {
                    writer.println("<tr><td>" + getKoreanName(entry.getKey()) + "</td><td>" + entry.getValue() + "</td></tr>");
                });
            writer.println("</table>");

            writer.println("<h2>Import 목록</h2>");
            writer.println("<ul class=\"list\">");
            result.getImports().forEach(imp -> writer.println("<li>" + escapeHtml(imp) + "</li>"));
            writer.println("</ul>");

            writer.println("<h2>Taglib URI 목록</h2>");
            writer.println("<ul class=\"list\">");
            result.getTaglibUris().forEach(uri -> writer.println("<li>" + escapeHtml(uri) + "</li>"));
            writer.println("</ul>");

            writer.println("</div>");
            writer.println("</body>");
            writer.println("</html>");
        }

        System.out.println("HTML 보고서가 생성되었습니다: " + outputFile.getAbsolutePath());
    }

    /**
     * 텍스트 보고서 파일 생성
     */
    public void generateTextReport(AnalysisResult result) throws IOException {
        // out 디렉토리 생성
        File outDir = new File("out");
        if (!outDir.exists()) {
            outDir.mkdirs();
        }

        String baseName = getFileNameWithoutExtension(new File(result.getFileName()));
        File outputFile = new File(outDir, baseName + "_report.txt");

        try (PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(outputFile), "UTF-8"))) {

            writer.println("=".repeat(80));
            writer.println("JSP 파일 분석 보고서");
            writer.println("=".repeat(80));
            writer.println("파일명: " + result.getFileName());
            writer.println("전체 라인 수: " + result.getTotalLines());
            writer.println("분석 일시: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            writer.println("=".repeat(80));

            writer.println("\n[ 요소별 통계 ]");
            writer.println("-".repeat(80));
            result.getElementCounts().entrySet().stream()
                .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                .forEach(entry -> {
                    writer.printf("  %-25s : %3d 개\n",
                        getKoreanName(entry.getKey()), entry.getValue());
                });

            writer.println("\n[ Import 목록 ]");
            writer.println("-".repeat(80));
            result.getImports().forEach(imp -> writer.println("  " + imp));

            writer.println("\n[ Taglib URI 목록 ]");
            writer.println("-".repeat(80));
            result.getTaglibUris().forEach(uri -> writer.println("  " + uri));

            writer.println("\n" + "=".repeat(80));
        }

        System.out.println("텍스트 보고서가 생성되었습니다: " + outputFile.getAbsolutePath());
    }

    /**
     * 파일 확장자를 제외한 파일명 반환
     */
    private String getFileNameWithoutExtension(File file) {
        String fileName = file.getName();
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot > 0) {
            return fileName.substring(0, lastDot);
        }
        return fileName;
    }

    /**
     * HTML 특수문자 이스케이프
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
     * JspElement enum의 한글 이름 반환
     */
    private String getKoreanName(JspElement element) {
        switch (element) {
            case PAGE_DIRECTIVE: return "Page 지시자";
            case INCLUDE_DIRECTIVE: return "Include 지시자";
            case TAGLIB_DIRECTIVE: return "Taglib 지시자";
            case SCRIPTLET: return "스크립틀릿";
            case EXPRESSION: return "표현식";
            case DECLARATION: return "선언부";
            case COMMENT: return "JSP 주석";
            case JSP_ACTION: return "JSP 액션 태그";
            case EL_EXPRESSION: return "EL 표현식";
            case JSTL_TAG: return "JSTL 태그";
            case JAVA_IMPORT: return "Import 문";
            default: return element.toString();
        }
    }
}