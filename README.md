# JSP 파일 분석 프로그램

JSP 파일을 분석하여 다양한 정보를 추출하고 보고서를 생성하는 Java 프로그램입니다.

## 주요 기능

### 분석 항목
- **JSP 지시자**: Page, Include, Taglib 지시자 추출
- **스크립트 요소**: 스크립틀릿, 표현식, 선언부 추출
- **표현 언어**: EL 표현식 (${...}) 추출
- **JSTL 태그**: Core, Format, Functions 등 JSTL 태그 추출
- **JSP 액션**: include, forward, useBean 등 액션 태그 추출
- **Import 분석**: Java import 구문 및 페이지 import 추출
- **Taglib 분석**: 사용된 태그 라이브러리 URI 목록

### 보안 검사
- **XSS 취약점**: 사용자 입력이 인코딩 없이 출력되는 경우 감지
- **SQL Injection 취약점**: 사용자 입력이 SQL 쿼리에 직접 사용되는 경우 감지

### 보고서 형식
- **Console**: 콘솔에 분석 결과 출력
- **HTML**: 웹 브라우저에서 볼 수 있는 상세한 HTML 보고서
- **Text**: 텍스트 파일 형식의 보고서

## 프로젝트 구조

```
JspAnalysis/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── jspanalysis/
│   │               ├── model/              # 데이터 모델
│   │               │   ├── JspElement.java
│   │               │   ├── JspComponent.java
│   │               │   └── AnalysisResult.java
│   │               ├── parser/             # JSP 파서
│   │               │   └── JspParser.java
│   │               ├── analyzer/           # 분석 엔진
│   │               │   └── JspAnalyzer.java
│   │               ├── reporter/           # 보고서 생성
│   │               │   └── ReportGenerator.java
│   │               └── JspAnalysisMain.java  # 메인 클래스
│   └── test/
│       └── resources/
│           └── sample.jsp              # 테스트용 샘플 JSP
├── compile.bat                         # 컴파일 스크립트
├── run.bat                             # 실행 스크립트
└── README.md
```

## 사용 방법

### 1. 컴파일

Windows:
```bash
compile.bat
```

Linux/Mac:
```bash
javac -encoding UTF-8 -d out src/main/java/com/jspanalysis/**/*.java
```

### 2. 실행

#### Windows:
```bash
# 콘솔 출력
run.bat src\test\resources\sample.jsp

# HTML 보고서 생성
run.bat src\test\resources\sample.jsp html

# 텍스트 보고서 생성
run.bat src\test\resources\sample.jsp text

# 모든 형식으로 출력
run.bat src\test\resources\sample.jsp all
```

#### Linux/Mac:
```bash
# 콘솔 출력
java -cp out com.jspanalysis.JspAnalysisMain src/test/resources/sample.jsp

# HTML 보고서 생성
java -cp out com.jspanalysis.JspAnalysisMain src/test/resources/sample.jsp html

# 모든 형식으로 출력
java -cp out com.jspanalysis.JspAnalysisMain src/test/resources/sample.jsp all
```

## 사용 예제

### 기본 분석 (콘솔 출력)
```bash
run.bat mypage.jsp
```

출력 예시:
```
================================================================================
JSP 파일 분석 보고서
================================================================================
파일명: sample.jsp
전체 라인 수: 95
분석 일시: 2025-12-01 15:30:45
================================================================================

[ 요소별 통계 ]
--------------------------------------------------------------------------------
  EL 표현식                  :  10 개
  스크립틀릿                 :   5 개
  JSTL 태그                  :   8 개
  Page 지시자                :   2 개
  ...

[ 보안 이슈 ]
--------------------------------------------------------------------------------
  [경고] Line 25: 잠재적 XSS 취약점 - 사용자 입력이 인코딩 없이 출력됨
  [경고] Line 18: 잠재적 SQL Injection 취약점 - 사용자 입력이 SQL 쿼리에 직접 사용됨
```

### HTML 보고서 생성
```bash
run.bat mypage.jsp html
```

`mypage_report.html` 파일이 생성되며, 웹 브라우저로 열어볼 수 있습니다.

### 모든 형식으로 출력
```bash
run.bat mypage.jsp all
```

콘솔 출력과 함께 HTML 및 텍스트 보고서 파일이 생성됩니다.

## 샘플 JSP 파일 테스트

프로젝트에 포함된 샘플 JSP 파일로 테스트할 수 있습니다:

```bash
run.bat src\test\resources\sample.jsp all
```

이 명령은 다양한 JSP 요소와 의도적인 보안 취약점이 포함된 샘플 파일을 분석합니다.

## 분석 결과 해석

### 보안 이슈
- **XSS 취약점**: `request.getParameter()` 등으로 받은 사용자 입력이 `<c:out>` 또는 인코딩 함수 없이 출력되는 경우
- **SQL Injection**: SQL 쿼리 문자열에 사용자 입력이 직접 연결되며 PreparedStatement를 사용하지 않는 경우

### 권장 사항
1. XSS 방지: `<c:out>` 태그 또는 `fn:escapeXml()` 함수 사용
2. SQL Injection 방지: PreparedStatement 사용 및 파라미터 바인딩

## 요구 사항

- Java Development Kit (JDK) 8 이상
- Windows의 경우 UTF-8 인코딩 지원

## 확장 가능성

이 프로그램은 다음과 같이 확장할 수 있습니다:

1. **추가 보안 검사**: Path Traversal, CSRF, Command Injection 등
2. **코드 품질 분석**: 복잡도 측정, 중복 코드 검사
3. **성능 분석**: 비효율적인 패턴 검사
4. **JSON/XML 보고서**: 다른 도구와의 연동을 위한 기계 판독 가능한 형식
5. **디렉토리 일괄 분석**: 여러 JSP 파일을 한 번에 분석

## 라이선스

이 프로젝트는 교육 및 분석 목적으로 자유롭게 사용할 수 있습니다.

## 기여

버그 리포트나 기능 제안은 환영합니다!
