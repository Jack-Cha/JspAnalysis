<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
	<head>
		<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
		<title>전자우편 보내기</title>
		<style>
		<!--
			<td> {font-size:12pt; font-weight:bold}
		-->
		</style>
		
		<script>
			function thePath() {
				var fileName = document.getElementById('attach').value;
				alert("fileName=" + fileName);
			}
		</script>
		
	</head>
	<body bgcolor="#FFEFA2" text="#804000">
		<p align="center"><img src="images/mailTitle.gif"></p>
		<form name="form1" method="post" action="sendmail.jsp">
			<table width="664" align="center" border="0">
				<tr>
					<td width="259" align="right">보내는 사람 이름 : </td>
					<td width="389" align="left">
						<input type="text" name="fromName">
					</td>
				</tr>
				<tr>
					<td width="259" align="right">보내는 사람 e-Mail 주소 : </td>
					<td width="389">
						<input type="text" name="fromEmail">
					</td>
				</tr>
				<tr>
					<td width="259" align="right"> 받는사람 e-Mail 주소 : </td>
					<td width="389">
						<input type="text" name="toEmail">
					</td>
				</tr>
				<tr>
					<td width="259" align="right">제목 : </td>
					<td width="389" align="left">
						<input type="text" name="subject" size="66">
					</td>
				</tr>
				<tr>
					<td width="259" height="31" valign="middle">
						<p align="right">메일형식 : </p>
					</td>
					<td width="389" height="31" valign="middle">
						<p align="left">
							<input type="radio" name="type" value="text" checked>Text&nbsp;
							<input type="radio" name="type" value="html">Hmtl
						</p>
					</td>
				</tr>
				<tr>
					<td width="259" align="right" valign="top" height="31">
						<p>첨부 File : </p>
					</td>
					<td width="389" height="31">
						<p>
							<input type="file" name="attach" accept=".txt, .xls, .xlsx, .ppt" onchange="thePath()">
							<!-- 
								file 을 선택하는 객체에서 file name 을 full path 로 제공하지 못하여 'sendmail.jsp' 에서 FileNotFound exception 이 발생한다
								이 문제를 해결하기 위해 file path 를 현재의 directory 로 임의 지정 했으나 근본적 해결이 필요하다.
							 -->
						</p>
					</td>
				</tr>
				<tr>
					<td width="259" align="right" valign="top" height="87">내용 : </td>
					<td width="405" height="87">
						<textarea name="contents" rows="9" cols="60"></textarea>
					</td>
				</tr>
				<tr>
					<td width="259"></td>
					<td width="389" align="left">
						<input type="submit" value="보내기">
						<input type="reset" value="다시작성">
					</td>
				</tr>
			</table>
		</form>
	</body>
</html>