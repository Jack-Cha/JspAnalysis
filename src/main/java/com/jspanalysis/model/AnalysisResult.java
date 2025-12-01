package com.jspanalysis.model;

import java.util.*;

/**
 * JSP 파일 분석 결과를 담는 클래스
 */
public class AnalysisResult {
    private String fileName;
    private int totalLines;
    private List<JspComponent> components;
    private Map<JspElement, Integer> elementCounts;
    private List<String> securityIssues;
    private List<String> imports;
    private List<String> taglibUris;

    public AnalysisResult(String fileName) {
        this.fileName = fileName;
        this.components = new ArrayList<>();
        this.elementCounts = new HashMap<>();
        this.securityIssues = new ArrayList<>();
        this.imports = new ArrayList<>();
        this.taglibUris = new ArrayList<>();
    }

    public void addComponent(JspComponent component) {
        components.add(component);
        elementCounts.put(component.getType(),
            elementCounts.getOrDefault(component.getType(), 0) + 1);
    }

    public void addSecurityIssue(String issue) {
        securityIssues.add(issue);
    }

    public void addImport(String importStatement) {
        imports.add(importStatement);
    }

    public void addTaglibUri(String uri) {
        taglibUris.add(uri);
    }

    // Getters
    public String getFileName() {
        return fileName;
    }

    public int getTotalLines() {
        return totalLines;
    }

    public void setTotalLines(int totalLines) {
        this.totalLines = totalLines;
    }

    public List<JspComponent> getComponents() {
        return components;
    }

    public Map<JspElement, Integer> getElementCounts() {
        return elementCounts;
    }

    public List<String> getSecurityIssues() {
        return securityIssues;
    }

    public List<String> getImports() {
        return imports;
    }

    public List<String> getTaglibUris() {
        return taglibUris;
    }
}
