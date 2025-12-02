package com.jspanalysis;

import com.jspanalysis.analyzer.JspAnalyzer;
import com.jspanalysis.model.AnalysisResult;
import com.jspanalysis.renderer.JspRenderer;
import com.jspanalysis.reporter.ReportGenerator;
import java.io.File;
import com.jspanalysis.renderer.HtmlToPngConverter;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

/**
 * JSP 파일 분석 프로그램의 메인 클래스
 *
 * 사용법:
 *   java com.jspanalysis.JspAnalysisMain <JSP파일경로> [출력형식]
 *
 * 출력형식:
 *   - console : 콘솔 출력 (기본값)
 *   - html    : HTML 파일로 저장
 *   - text    : 텍스트 파일로 저장
 *   - all     : 모든 형식으로 출력
 *   - render-html : JSP를 렌더링된 HTML로 생성
 *   - render-png  : JSP를 렌더링된 PNG 이미지로 생성
 *   - render-all  : JSP를 렌더링된 HTML과 PNG 모두 생성
 */
public class JspAnalysisMain {

    public static void main(String[] args) {
        // 인자 검증
        if (args.length < 1) {
            printUsage();
            System.exit(1);
        }

        String jspFilePath = args[0];
        String outputFormat = args.length > 1 ? args[1].toLowerCase() : "console";

        // JSP 파일 존재 여부 확인
        File jspFile = new File(jspFilePath);
        if (!jspFile.exists()) {
            System.err.println("오류: 파일을 찾을 수 없습니다 - " + jspFilePath);
            System.exit(1);
        }

        if (!jspFile.isFile()) {
            System.err.println("오류: 올바른 파일이 아닙니다 - " + jspFilePath);
            System.exit(1);
        }

        try {
            // JSP 파일 분석
            System.out.println("JSP 파일 분석 중: " + jspFile.getName());
            System.out.println("파일 경로: " + jspFile.getAbsolutePath());
            System.out.println();

            JspAnalyzer analyzer = new JspAnalyzer();
            AnalysisResult result = analyzer.analyze(jspFile);

            // 출력 형식에 따라 결과 처리
            if (outputFormat.startsWith("render-")) {
                handleRendering(jspFile, outputFormat);
            } else {
                handleAnalysisReport(result, outputFormat);
            }

        } catch (Exception e) {
            System.err.println("오류가 발생했습니다: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 분석 리포트 생성 처리
     */
    private static void handleAnalysisReport(AnalysisResult result, String format) throws IOException {
        ReportGenerator reportGenerator = new ReportGenerator();
        switch (format) {
            case "console":
                reportGenerator.generateConsoleReport(result);
                break;
            case "html":
                reportGenerator.generateHtmlReport(result);
                break;
            case "text":
                reportGenerator.generateTextReport(result);
                break;
            case "all":
                reportGenerator.generateConsoleReport(result);
                reportGenerator.generateHtmlReport(result);
                reportGenerator.generateTextReport(result);
                break;
            default:
                System.err.println("오류: 알 수 없는 출력 형식입니다 - " + format);
                printUsage();
                break;
        }
    }

    /**
     * JSP 렌더링 처리
     */
    private static void handleRendering(File jspFile, String format) throws IOException {
        // out 디렉토리 생성
        File outDir = new File("out");
        if (!outDir.exists()) {
            outDir.mkdirs();
        }

        JspRenderer renderer = new JspRenderer();
        String renderedHtml = renderer.renderToHtml(jspFile);

        String baseName = getFileNameWithoutExtension(jspFile);
        File htmlFile = new File(outDir, baseName + "_rendered.html");

        // HTML 파일 생성
        if (format.equals("render-html") || format.equals("render-all")) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(htmlFile, false))) { // UTF-8 인코딩 지정
                writer.write(renderedHtml);
                System.out.println("성공: 렌더링된 HTML 파일 저장 - " + htmlFile.getAbsolutePath());
            }
        }

        // PNG 파일 생성
        if (format.equals("render-png") || format.equals("render-all")) {
            File pngFile = new File(outDir, baseName + "_rendered.png");
            HtmlToPngConverter converter = new HtmlToPngConverter();
            try {
                converter.convertToPng(htmlFile, pngFile);
                System.out.println("성공: 렌더링된 PNG 파일 저장 - " + pngFile.getAbsolutePath());
            } catch (IOException e) {
                System.err.println("오류: PNG 파일 생성 실패 - " + e.getMessage());
            }
        }
    }

    /**
     * 프로그램 사용법 출력
     */
    private static void printUsage() {
        System.out.println("\n=== JSP 파일 분석 프로그램 ===");
        System.out.println("\n사용법:");
        System.out.println("  java com.jspanalysis.JspAnalysisMain <JSP파일경로> [출력형식]");
        System.out.println("\n출력형식 옵션:");
        System.out.println("  [분석 보고서]");
        System.out.println("    console      : 콘솔에 출력 (기본값)");
        System.out.println("    html         : HTML 분석 보고서 파일로 저장");
        System.out.println("    text         : 텍스트 분석 보고서 파일로 저장");
        System.out.println("    all          : 모든 분석 보고서 형식으로 출력");
        System.out.println("\n  [화면 렌더링]");
        System.out.println("    render-html  : JSP를 렌더링된 HTML 파일로 생성");
        System.out.println("    render-png   : JSP를 렌더링된 PNG 이미지로 생성");
        System.out.println("    render-all   : JSP를 렌더링된 HTML과 PNG 모두 생성");
        System.out.println("\n예제:");
        System.out.println("  java com.jspanalysis.JspAnalysisMain test.jsp");
        System.out.println("  java com.jspanalysis.JspAnalysisMain test.jsp html");
        System.out.println("  java com.jspanalysis.JspAnalysisMain test.jsp render-html");
        System.out.println("  java com.jspanalysis.JspAnalysisMain test.jsp render-all");
        System.out.println();
    }

    /**
     * 파일 확장자를 제외한 파일명 반환
     */
    private static String getFileNameWithoutExtension(File file) {
        String fileName = file.getName();
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot > 0) {
            return fileName.substring(0, lastDot);
        }
        return fileName;
    }
}