package com.jspanalysis.renderer;

import java.io.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.BadLocationException;

/**
 * HTML 파일을 PNG 이미지로 변환하는 클래스
 *
 * 이 클래스는 Java Swing의 HTMLEditorKit을 사용하여 HTML을 렌더링하고
 * 이미지로 캡처합니다. 복잡한 CSS나 JavaScript는 완전히 지원되지 않을 수 있습니다.
 *
 * 더 정확한 렌더링이 필요한 경우 Selenium WebDriver와 같은 도구를 사용하세요.
 */
public class HtmlToPngConverter {

    private static final int DEFAULT_WIDTH = 1024;
    private static final int DEFAULT_HEIGHT = 768;
    private static final int PADDING = 20;

    /**
     * HTML 파일을 PNG 이미지로 변환
     *
     * @param htmlFile HTML 파일
     * @param outputPngFile 출력 PNG 파일
     * @throws IOException 파일 읽기/쓰기 오류
     */
    public void convertToPng(File htmlFile, File outputPngFile) throws IOException {
        convertToPng(htmlFile, outputPngFile, DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    /**
     * HTML 파일을 PNG 이미지로 변환 (크기 지정)
     *
     * @param htmlFile HTML 파일
     * @param outputPngFile 출력 PNG 파일
     * @param width 이미지 너비
     * @param height 이미지 높이
     * @throws IOException 파일 읽기/쓰기 오류
     */
    public void convertToPng(File htmlFile, File outputPngFile, int width, int height) throws IOException {
        // HTML 파일 읽기
        String htmlContent = readHtmlFile(htmlFile);

        // HTML을 이미지로 렌더링
        BufferedImage image = renderHtmlToImage(htmlContent, width, height);

        // 이미지를 파일로 저장
        ImageIO.write(image, "png", outputPngFile);

        System.out.println("PNG 이미지가 생성되었습니다: " + outputPngFile.getAbsolutePath());
        System.out.println("이미지 크기: " + width + "x" + height + " pixels");
    }

    /**
     * HTML 파일의 내용을 문자열로 읽기
     */
    private String readHtmlFile(File htmlFile) throws IOException {
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(htmlFile), "UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }

    /**
     * HTML 문자열을 BufferedImage로 렌더링
     */
    private BufferedImage renderHtmlToImage(String htmlContent, int width, int height) {
        JEditorPane editorPane = new JEditorPane();
        editorPane.setEditable(false);

        // HTMLEditorKit을 사용하여 HTML 렌더링
        HTMLEditorKit kit = new HTMLEditorKit();
        editorPane.setEditorKit(kit);

        try {
            // HTML 내용 설정
            editorPane.setText(htmlContent);

            // JEditorPane의 크기 설정
            editorPane.setSize(width - PADDING * 2, height - PADDING * 2);

            // 레이아웃 계산
            editorPane.validate();

        } catch (Exception e) {
            e.printStackTrace();
        }

        // BufferedImage 생성
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();

        // 배경색 설정
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, width, height);

        // JEditorPane의 내용을 이미지에 그리기
        g2d.translate(PADDING, PADDING);
        editorPane.paint(g2d);

        g2d.dispose();

        return image;
    }

    /**
     * HTML 문자열을 직접 PNG로 변환
     *
     * @param htmlContent HTML 문자열
     * @param outputPngFile 출력 PNG 파일
     * @throws IOException 파일 쓰기 오류
     */
    public void convertHtmlStringToPng(String htmlContent, File outputPngFile) throws IOException {
        convertHtmlStringToPng(htmlContent, outputPngFile, DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    /**
     * HTML 문자열을 직접 PNG로 변환 (크기 지정)
     *
     * @param htmlContent HTML 문자열
     * @param outputPngFile 출력 PNG 파일
     * @param width 이미지 너비
     * @param height 이미지 높이
     * @throws IOException 파일 쓰기 오류
     */
    public void convertHtmlStringToPng(String htmlContent, File outputPngFile, int width, int height) throws IOException {
        BufferedImage image = renderHtmlToImage(htmlContent, width, height);
        ImageIO.write(image, "PNG", outputPngFile);

        System.out.println("PNG 이미지가 생성되었습니다: " + outputPngFile.getAbsolutePath());
    }

    /**
     * Selenium WebDriver가 사용 가능한지 확인
     * (실제로는 클래스패스에 Selenium이 있는지 확인)
     */
    public static boolean isSeleniumAvailable() {
        try {
            Class.forName("org.openqa.selenium.WebDriver");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    /**
     * 사용 가능한 변환 방법에 대한 정보 출력
     */
    public static void printConverterInfo() {
        System.out.println("\n=== HTML to PNG 변환 정보 ===");
        System.out.println("현재 사용 중인 방법: Java Swing HTMLEditorKit");
        System.out.println("지원 범위: 기본 HTML 및 간단한 CSS");
        System.out.println();

        if (isSeleniumAvailable()) {
            System.out.println("Selenium WebDriver 사용 가능: 예");
            System.out.println("더 정확한 렌더링을 위해 SeleniumHtmlToPngConverter를 사용할 수 있습니다.");
        } else {
            System.out.println("Selenium WebDriver 사용 가능: 아니오");
            System.out.println("더 정확한 렌더링이 필요한 경우 Selenium WebDriver를 설치하세요:");
            System.out.println("  - Maven: org.seleniumhq.selenium:selenium-java");
            System.out.println("  - Chrome Driver 또는 Firefox GeckoDriver 필요");
        }
        System.out.println();
    }
}