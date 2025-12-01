package com.jspanalysis;

import com.jspanalysis.analyzer.JspAnalyzer;
import com.jspanalysis.model.AnalysisResult;
import com.jspanalysis.reporter.ReportGenerator;
import java.io.File;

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

            // 보고서 생성
            ReportGenerator reportGenerator = new ReportGenerator();

            switch (outputFormat) {
                case "console":
                    reportGenerator.generateConsoleReport(result);
                    break;

                case "html":
                    File htmlOutput = new File(jspFile.getParent(),
                        getFileNameWithoutExtension(jspFile) + "_report.html");
                    reportGenerator.generateHtmlReport(result, htmlOutput);
                    break;

                case "text":
                    File textOutput = new File(jspFile.getParent(),
                        getFileNameWithoutExtension(jspFile) + "_report.txt");
                    reportGenerator.generateTextReport(result, textOutput);
                    break;

                case "all":
                    reportGenerator.generateConsoleReport(result);
                    File htmlOut = new File(jspFile.getParent(),
                        getFileNameWithoutExtension(jspFile) + "_report.html");
                    File textOut = new File(jspFile.getParent(),
                        getFileNameWithoutExtension(jspFile) + "_report.txt");
                    reportGenerator.generateHtmlReport(result, htmlOut);
                    reportGenerator.generateTextReport(result, textOut);
                    break;

                default:
                    System.err.println("오류: 알 수 없는 출력 형식 - " + outputFormat);
                    printUsage();
                    System.exit(1);
            }

            System.out.println("\n분석이 완료되었습니다.");

        } catch (Exception e) {
            System.err.println("분석 중 오류가 발생했습니다: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    /**
     * 사용법 출력
     */
    private static void printUsage() {
        System.out.println("\n=== JSP 파일 분석 프로그램 ===");
        System.out.println("\n사용법:");
        System.out.println("  java com.jspanalysis.JspAnalysisMain <JSP파일경로> [출력형식]");
        System.out.println("\n출력형식 옵션:");
        System.out.println("  console  : 콘솔에 출력 (기본값)");
        System.out.println("  html     : HTML 파일로 저장");
        System.out.println("  text     : 텍스트 파일로 저장");
        System.out.println("  all      : 모든 형식으로 출력");
        System.out.println("\n예제:");
        System.out.println("  java com.jspanalysis.JspAnalysisMain test.jsp");
        System.out.println("  java com.jspanalysis.JspAnalysisMain test.jsp html");
        System.out.println("  java com.jspanalysis.JspAnalysisMain test.jsp all");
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
