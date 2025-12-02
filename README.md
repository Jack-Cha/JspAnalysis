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

### 화면 렌더링 (NEW!)
- **Rendered HTML**: JSP 파일을 시각적으로 렌더링된 HTML 파일로 생성
  - JSP 표현식, EL, JSTL 태그 등을 시각적으로 표현
  - 색상으로 구분된 동적 요소 (주황색: JSP 표현식, 노란색: EL 표현식)
  - 웹 브라우저에서 바로 확인 가능
- **Rendered PNG**: 렌더링된 HTML을 PNG 이미지로 변환
  - 화면 캡처 형태로 JSP 페이지 미리보기
  - 문서화 및 시각적 검토에 유용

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
│   │               ├── renderer/           # 렌더링 엔진 (NEW!)
│   │               │   ├── JspRenderer.java
│   │               │   └── HtmlToPngConverter.java
│   │               └── JspAnalysisMain.java  # 메인 클래스
│   └── test/
│       └── resources/
│           └── sample.jsp              # 테스트용 샘플 JSP
│
├── bin/                                # 컴파일된 .class 파일
│   └── com/jspanalysis/*.class
│
├── out/                                # 렌더링 결과 파일 (NEW!)
│   ├── *_rendered.html
│   └── *_rendered.png
│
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

# 모든 분석 보고서 형식으로 출력
run.bat src\test\resources\sample.jsp all

# JSP를 렌더링된 HTML로 생성
run.bat src\test\resources\sample.jsp render-html

# JSP를 렌더링된 PNG 이미지로 생성
run.bat src\test\resources\sample.jsp render-png

# JSP를 렌더링된 HTML과 PNG 모두 생성
run.bat src\test\resources\sample.jsp render-all
```

#### Linux/Mac:
```bash
# 콘솔 출력
java -cp out com.jspanalysis.JspAnalysisMain src/test/resources/sample.jsp

# HTML 보고서 생성
java -cp out com.jspanalysis.JspAnalysisMain src/test/resources/sample.jsp html

# 모든 분석 보고서 형식으로 출력
java -cp out com.jspanalysis.JspAnalysisMain src/test/resources/sample.jsp all

# JSP 화면 렌더링
java -cp out com.jspanalysis.JspAnalysisMain src/test/resources/sample.jsp render-html
java -cp out com.jspanalysis.JspAnalysisMain src/test/resources/sample.jsp render-png
java -cp out com.jspanalysis.JspAnalysisMain src/test/resources/sample.jsp render-all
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

### JSP 화면 렌더링 (NEW!)

#### 렌더링된 HTML 생성
```bash
run.bat mypage.jsp render-html
```

`mypage_rendered.html` 파일이 생성되며, JSP의 동적 요소가 색상으로 구분되어 표시됩니다:
- **주황색**: JSP 표현식 `<%= ... %>`
- **노란색**: EL 표현식 `${...}`
- **하늘색**: JSTL 태그 `<c:out>`
- **보라색**: 날짜 포맷 태그
- **초록색/파란색 테두리**: JSTL 제어 구조 (forEach, if, choose)

#### PNG 이미지 생성
```bash
run.bat mypage.jsp render-png
```

`mypage_rendered.png` 파일이 생성되며, JSP 페이지의 시각적 미리보기를 제공합니다.
기본 해상도는 1024x768 픽셀이며, 내용에 따라 높이가 자동 조정됩니다.

#### HTML과 PNG 모두 생성
```bash
run.bat mypage.jsp render-all
```

두 형식 모두 한 번에 생성됩니다.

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

## 렌더링 기능 상세

### JspRenderer 클래스
JSP 파일의 동적 요소를 시각적으로 표현 가능한 HTML로 변환합니다:
- JSP 지시자, 선언부, 주석 제거
- 스크립틀릿을 HTML 주석으로 변환
- JSP 표현식, EL, JSTL 태그를 색상이 있는 span/div로 변환
- HTML 구조 유지 및 스타일 추가

### HtmlToPngConverter 클래스
Java Swing의 HTMLEditorKit을 사용하여 HTML을 PNG 이미지로 변환합니다:
- 기본 HTML 및 CSS 지원
- 안티앨리어싱 적용으로 깔끔한 텍스트 렌더링
- 내용 길이에 따른 자동 높이 조정
- 외부 의존성 없이 순수 Java로 구현

**참고**: 복잡한 CSS나 JavaScript는 완전히 지원되지 않을 수 있습니다.
더 정확한 렌더링이 필요한 경우 Selenium WebDriver와 같은 도구를 추가로 사용할 수 있습니다.

## 확장 가능성

이 프로그램은 다음과 같이 확장할 수 있습니다:

1. **추가 보안 검사**: Path Traversal, CSRF, Command Injection 등
2. **코드 품질 분석**: 복잡도 측정, 중복 코드 검사
3. **성능 분석**: 비효율적인 패턴 검사
4. **JSON/XML 보고서**: 다른 도구와의 연동을 위한 기계 판독 가능한 형식
5. **디렉토리 일괄 분석**: 여러 JSP 파일을 한 번에 분석
6. **고급 렌더링**: Selenium WebDriver를 이용한 더 정확한 렌더링
7. **렌더링 옵션**: 이미지 크기, 뷰포트 설정 등 커스터마이징

## 라이선스

이 프로젝트는 교육 및 분석 목적으로 자유롭게 사용할 수 있습니다.

## 기여

버그 리포트나 기능 제안은 환영합니다!
