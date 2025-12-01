package com.jspanalysis.model;

/**
 * JSP 파일에서 발견된 개별 컴포넌트를 나타내는 클래스
 */
public class JspComponent {
    private JspElement type;
    private String content;
    private int lineNumber;
    private String attribute;

    public JspComponent(JspElement type, String content, int lineNumber) {
        this.type = type;
        this.content = content;
        this.lineNumber = lineNumber;
    }

    public JspComponent(JspElement type, String content, int lineNumber, String attribute) {
        this.type = type;
        this.content = content;
        this.lineNumber = lineNumber;
        this.attribute = attribute;
    }

    public JspElement getType() {
        return type;
    }

    public String getContent() {
        return content;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public String getAttribute() {
        return attribute;
    }

    @Override
    public String toString() {
        return String.format("[%s] Line %d: %s", type, lineNumber, content);
    }
}
