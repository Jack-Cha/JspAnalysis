<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
	<title>도서정보 입력</title>
	<style type="text/css">
		body {
			background-repeat:no-repeat;
			background-position:center center;
			background-attachment:fixed;
		}
		input {
			background:;
			border-width:1;
			border-color:black;
			height:20px;
			font-size:9pt;
			font-family:굴림;
			color:black;
		}
		textarea {
			background:;
			font-size:9pt;
			font-family:굴림;
			color:black;
			border:1 solid black;
		}
		td {
			font-family:verdana;
			font-size:10pt;
			font-weight:900;
		}
	</style>
	<script>
		function msgAndFocus(field, message) {
			alert(message);
			eval(field + ".focus()");
		}

		function checkData() {
			var field = "form1.isbn";

			if (eval(field + ".value.length") == 0) {
				msgAndFocus(field, "ISBN을 입력해 주세요 !");
				return false;
			}
			if (! /\d{2}-\d{3}-\d{4}-\d/.test(eval(field + ".value"))) {
				msgAndFocus(field, "ISBN을 'dd-ddd-dddd-d' Format 으로 입력해 주세요 !");
				return false;
			}
			field = "form1.title";
			if (eval(field + ".value.length") == 0) {
				msgAndFocus(field, "Title을 입력해 주세요 !");
				return false;
			}
			field = "form1.author";
			if (eval(field + ".value.length") == 0) {
				msgAndFocus(field, "Author를 입력해 주세요 !");
				return false;
			}
			field = "form1.publisher";
			if (eval(field + ".value.length") == 0) {
				msgAndFocus(field, "Publisher를 입력해 주세요 !");
				return false;
			}
			field = "form1.price";
			if (eval(field + ".value.length") == 0) {
				msgAndFocus(field, "Price를 입력해 주세요 !");
				return false;
			}
			if (isNaN(eval(field + ".value")) || ! /\d{3,6}/.test(eval(field + ".value"))) {
				msgAndFocus(field, "Price를 숫자 3~6자리 Format 으로 입력해 주세요 !");
				return false;
			}
			var price = Number(eval(field + ".value"));
			if (price < 100 || price > 999999) {
				msgAndFocus(field, "Price 는 100~999999 의 값을 입력해 주세요 !");
				return false;
			}
			field = "form1.category";
			if (eval(field + ".value.length") == 0) {
				msgAndFocus(field, "Category를 입력해 주세요 !");
				return false;
			}
			form1.submit();
		}
	</script>
</head>
<body bgcolor="#FFE6FD" text="black" background="imagges/bg01.png">
	<br><br>
	<form name="form1" action="book_act.jsp" method="post">
		<table align="center" border="0" width="457" cellpadding="0" cellspacing="0">
			<tr>
				<td width="403" height="43" colspan="2" align="left">
					<p align="center">
						<font size="3">Books Information</font>
					</p>
				</td>
			</tr>
			<tr>
				<td width="97" height="33">ISBN</td>
				<td width="306" height="33">
					<input type="text" name="isbn" size="40" maxlength="13">
				</td>
			</tr>
			<tr>
				<td width="97" height="33">Title</td>
				<td width="306" height="33">
					<input type="text" name="title" size="40" maxlength="40">
				</td>
			</tr>
			<tr>
				<td width="97" height="33">Author</td>
				<td width="306" height="33">
					<input type="text" name="author" size="40" maxlength="40">
				</td>
			</tr>
			<tr>
				<td width="97" height="33">Publisher</td>
				<td width="306" height="33">
					<input type="text" name="publisher" size="40" maxlength="40">
				</td>
			</tr>
			<tr>
				<td width="97" height="33">Price</td>
				<td width="306" height="33">
					<input type="text" name="price" size="40" maxlength="6">
				</td>
			</tr>
			<tr>
				<td width="97" height="33">Category</td>
				<td width="306" height="33">
					<input type="text" name="category" size="40" maxlength="40">
				</td>
			</tr>
			<tr>
				<td width="97" height="156">Description</td>
				<td width="306" height="156">
					<textarea name="description" rows="7" cols="40"></textarea>
				</td>
			</tr>
			<tr>
				<td width="403" height="19" colspan="2">
					<p align="center">
						<input type="button" value=" submit " onclick="checkData()">
						<input type="reset" value="  reset  ">
						<input type="button" value="    list    " onclick="location.href='book_list.jsp'">
					</p>
				</td>
			</tr>
		</table>
	</form>
</body>
</html>