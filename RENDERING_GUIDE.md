# JSP 화면 렌더링 가이드

이 문서는 JSP Analysis 프로그램의 새로운 화면 렌더링 기능에 대한 상세 가이드입니다.

## 기능 개요

JSP 파일을 시각적으로 렌더링하여 HTML 파일이나 PNG 이미지로 저장할 수 있습니다.
이 기능은 다음과 같은 경우에 유용합니다:

- JSP 페이지의 시각적 미리보기
- 문서화 및 리뷰 자료 생성
- JSP 코드의 동적 요소 파악
- 스크린샷이 필요한 경우

## 사용 방법

### 1. 렌더링된 HTML 생성

```bash
java com.jspanalysis.JspAnalysisMain <jsp파일> render-html
```

**출력 파일**: `<jsp파일명>_rendered.html`

**특징**:
- JSP의 동적 요소가 색상으로 시각화됨
- 웹 브라우저에서 바로 확인 가능
- HTML 구조 유지

### 2. PNG 이미지 생성

```bash
java com.jspanalysis.JspAnalysisMain <jsp파일> render-png
```

**출력 파일**: `<jsp파일명>_rendered.png`

**특징**:
- 기본 해상도: 1024x768 픽셀
- 내용 길이에 따라 높이 자동 조정
- 문서나 프레젠테이션에 바로 삽입 가능

### 3. HTML과 PNG 모두 생성

```bash
java com.jspanalysis.JspAnalysisMain <jsp파일> render-all
```

두 형식의 파일을 한 번에 생성합니다.

## 렌더링 결과 해석

### 색상 코드

렌더링된 HTML에서 JSP의 동적 요소는 다음과 같이 색상으로 구분됩니다:

| 요소 | 색상 | 예시 |
|------|------|------|
| JSP 표현식 | 주황색 배경 (#ffe0b2) | `<%= userName %>` |
| EL 표현식 | 노란색 배경 (#fff9c4) | `${user.name}` |
| JSTL <c:out> | 하늘색 배경 (#e1f5fe) | `<c:out value="${item}"/>` |
| 날짜 포맷 | 보라색 배경 (#f3e5f5) | `<fmt:formatDate .../>` |
| forEach 블록 | 초록색 좌측 테두리 | `<c:forEach>` |
| IF 블록 | 파란색 좌측 테두리 | `<c:if>` |
| Choose 블록 | 주황색 좌측 테두리 | `<c:choose>` |

### JSP 요소 처리 방식

1. **지시자 (Directives)**: 제거됨
   - `<%@ page ... %>`
   - `<%@ include ... %>`
   - `<%@ taglib ... %>`

2. **스크립틀릿 (Scriptlets)**: HTML 주석으로 변환
   - `<% ... %>` → `<!-- Java code: ... -->`

3. **표현식 (Expressions)**: 색상 있는 span으로 표시
   - `<%= ... %>` → `[...]`

4. **선언부 (Declarations)**: 제거됨
   - `<%! ... %>`

5. **JSP 액션 (Actions)**: 시각적 표시 또는 주석
   - `<jsp:include>` → 점선 테두리 박스
   - `<jsp:useBean>` → 주석

6. **JSTL 태그**: 색상 있는 div/span으로 변환
   - 제어 구조는 테두리 표시
   - 출력 태그는 배경색 표시

## 예제

### 입력 JSP
```jsp
<%@ page contentType="text/html; charset=UTF-8" %>
<html>
<body>
    <h1>사용자 정보</h1>
    <p>이름: <%= userName %></p>
    <p>이메일: ${user.email}</p>
    <c:if test="${user.isAdmin}">
        <p>관리자 권한</p>
    </c:if>
</body>
</html>
```

### 출력 렌더링 HTML
JSP 표현식과 EL이 색상으로 표시되며, JSTL if 블록은 파란색 테두리로 구분됩니다.

## 기술 상세

### JspRenderer 클래스
- **역할**: JSP를 렌더링 가능한 HTML로 변환
- **처리 과정**:
  1. JSP 파일 읽기 (UTF-8 인코딩)
  2. 정규표현식으로 JSP 요소 파싱
  3. 각 요소를 HTML+CSS로 변환
  4. 완전한 HTML 문서로 래핑

### HtmlToPngConverter 클래스
- **역할**: HTML을 PNG 이미지로 변환
- **사용 기술**: Java Swing HTMLEditorKit
- **렌더링 품질**:
  - 안티앨리어싱 활성화
  - 텍스트 안티앨리어싱
  - 고품질 렌더링 모드
- **제한사항**:
  - 복잡한 CSS3는 완전히 지원되지 않음
  - JavaScript는 실행되지 않음
  - 외부 리소스 로딩 제한적

## 제한사항 및 주의사항

1. **동적 데이터**: 실제 데이터 값은 표시되지 않고 변수명/표현식만 표시됩니다.
2. **외부 파일**: `<%@ include %>` 파일은 포함되지 않습니다.
3. **CSS 지원**: 기본 CSS만 지원되며, 복잡한 레이아웃은 제한적입니다.
4. **JavaScript**: 실행되지 않습니다.
5. **이미지**: 외부 이미지는 로드되지 않을 수 있습니다.

## 고급 렌더링 (향후 계획)

더 정확한 렌더링이 필요한 경우, 다음 도구들을 추가로 사용할 수 있습니다:

- **Selenium WebDriver**: 실제 브라우저 엔진을 사용한 렌더링
- **Puppeteer**: Headless Chrome을 이용한 렌더링
- **wkhtmltopdf/wkhtmltoimage**: 커맨드라인 렌더링 도구

## 문제 해결

### Q: PNG 이미지가 깨져 보입니다
A: Java의 기본 폰트 설정을 확인하세요. 한글 폰트가 설치되어 있어야 합니다.

### Q: CSS가 제대로 적용되지 않습니다
A: HTMLEditorKit은 기본 CSS만 지원합니다. 복잡한 레이아웃의 경우 render-html로 생성 후 브라우저에서 확인하세요.

### Q: 이미지 크기를 조정하고 싶습니다
A: 현재는 기본 크기(1024x768)만 지원합니다. 향후 버전에서 커스터마이징 옵션이 추가될 예정입니다.

## 피드백

이 기능에 대한 피드백이나 개선 제안이 있으시면 GitHub Issues를 통해 알려주세요!
