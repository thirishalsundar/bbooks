<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<html>
    <head>
        <title>Order - bbooks</title>
        <link rel="stylesheet" href="/bbooks/css/styles.css" />
        <link rel="stylesheet" href="/bbooks/css/index.css" />
		<script src="https://global.oktacdn.com/okta-auth-js/7.2.0/okta-auth-js.min.js" type="text/javascript"></script>
        <script src="https://cdnjs.cloudflare.com/ajax/libs/crypto-js/4.0.0/crypto-js.min.js"></script>
		<script src="/bbooks/js/auth-conf.js"></script>
		<script src="/bbooks/js/crypto.js"></script>
        <script src="/bbooks/js/order.js"></script>
    </head>
    <body>
        <div class="pageDiv">
        <jsp:include page="/components/header.jsp" />
        <div style="margin-top: 15%" class="page-body">
            <h3>Order page expired</h3>
            <div style="width: 30%">
                <p>Your order page can be viewed only once. To view your order go to <a style="font-weight: bold; text-decoration: underline;" href="http://localhost:6789/bbooks/profile/view?userName=${userName}">transactions</a></p>
            </div>
            <a class="btn-class" style="background-color: var(--primary); color: var(--background); margin-top: 20px;" href="/bbooks" >Go Home</a>
        </div>
    </body>
</html>
