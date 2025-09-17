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
            <c:if test="${trans_state == 'success'}">
            <h3>Order successfull</h3>
                <div style="width: 30%; text-align: center;">
                    <c:if test="${ transaction.type == 'RNTB' }">
                        <p>
                        Thanks for renting our book
                        You have rented ${book.name} on ${transaction.done_on.toString().substring(0, 10)} for Rs. ${transaction.amount }. Your transaction ID is ${transaction.id}. You may not receive the actual book but we do recommend you to find the book by googling it along with .pdf. No thanks.
                        </p>
                    </c:if>
                    <c:if test="${ transaction.type == 'BUY' }">
                        <p>
                        Thanks for buying our book
                        You have bought ${book.name} on ${ transaction.done_on.toString().substring(0, 10) } for Rs. ${ transaction.amount }. Your transaction ID is ${transaction.id}. You may not receive the actual book but we do recommend you to find the book by googling it along with .pdf. No thanks.
                        </p>
                    </c:if>
                </div>
                <a class="btn-class" style="background-color: var(--primary); color: var(--background); margin-top: 20px;" href="/bbooks" >Go Home</a>
            </c:if>
            <c:if test="${trans_state == 'failed'}">
            <h3>Order cancelled </h3>
                <div class="">
                        <p>
                        No Thanks for renting our book
                        Your transaction was cancelled
                        </p>
                </div>
            <a class="btn-class" style="background-color: var(--primary); color: var(--background); margin-top: 20px;" href="/bbooks" >Go Home</a>
            </c:if>
        </div>
    </body>
</html>
