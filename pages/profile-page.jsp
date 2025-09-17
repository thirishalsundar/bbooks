<%@page
    import = "models.Profile"
    import = "models.Transaction"
    import = "java.util.HashMap"
%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<html>
    <head>
        <title>Profile - ${ profile.username }</title>
        <link rel="stylesheet" href="/bbooks/css/profile-page.css" />
        <link rel="stylesheet" href="/bbooks/css/styles.css" />
		<script src="https://global.oktacdn.com/okta-auth-js/7.2.0/okta-auth-js.min.js" type="text/javascript"></script>
        <script src="https://cdnjs.cloudflare.com/ajax/libs/crypto-js/4.0.0/crypto-js.min.js"></script>
		<script src="/bbooks/js/auth-conf.js"></script>
		<script src="/bbooks/js/crypto.js"></script>
        <script src="/bbooks/js/profile-page.js"></script>
    </head>
    <body>
        <div class="page-body">
            <jsp:include page="/components/header.jsp" />
            <div class="page-div">
                <div class="page-container">
                    <h2>Profile</h2>
                    <div class="flex" style="gap: 20px;">
                        <p style="font-weight: bold; color: gray;">First Name:</p>
                        <p>${ profile.first_name }</p>
                    </div>
                    <div class="flex" style="gap: 20px;">
                        <p style="font-weight: bold; color: gray;">Last Name:</p>
                        <p>${ profile.last_name }</p>
                    </div>
                    <div class="flex" style="gap: 20px;">
                        <p style="font-weight: bold; color: gray;">Username:</p>
                        <p>${ profile.username }</p>
                    </div>
                    <div class="flex" style="gap: 20px;">
                        <p style="font-weight: bold; color: gray;">Phone:</p>
                        <p>${ profile.phone }</p>
                    </div>
                    <div class="flex" style="gap: 20px;">
                        <p style="font-weight: bold; color: gray;">Email:</p>
                        <p>${ profile.email }</p>
                    </div>
                    <div class="flex" style="gap: 20px;">
                        <p style="font-weight: bold; color: gray;">Auth type:</p>
                        <p>${ profile.auth_type }</p>
                    </div>
                </div>
                <hr style="margin-left: 60px; margin-right: 60px;" />
                <div class="page-container-2">
                    <h2 style="margin-bottom: 2px;">Transactions</h2>
                    <hr style="width: 100%; color: #f2f2f2; margin-bottom: 20px;" />
                    <div id="transactions-list" class="transactions-list">
                    <c:if test="${transactions.size() == 0}">
                        <p class="removeMargin" style="margin-left: 10px;">No transactions yet</p>
                    </c:if>
                    <c:forEach items="${ transactions }" var="transaction" >
                        <div class="transaction-div">
                            <div class="transaction-left">
                                <div>
                                    <img height="120" src="${ books[transaction.id].image_url }" />
                                </div>
                                <div class="flex-col" style="gap: 10px;">
                                    <h3 class="removeMargin"> ${ books[transaction.id].name } </h3>
                                    <p class="removeMargin">
                                        Status: <span class="value-pair">${ transTypes[transaction.type] }</span>
                                    </p>
                                    <p class="removeMargin">
                                        Amount: <span class="value-pair">${ transaction.amount }</span>
                                    </p>
                                    <p class="removeMargin">
                                        Done on: <span class="value-pair">${ transaction.done_on.toString().substring(0, 10) }</span>
                                    </p>
                                </div>
                            </div>
                            <div class="transaction-right">
                                <c:if test="${transaction.type == 'RNTB' }">
                                    <button onclick="toggleReturnBook(${transaction.id})" style="background-color: var(--accent); color: var(--background)" class="btn-class">Return Book</button>
                                </c:if>
                            </div>
                        </div>

                        <hr style="width: 100%; color: #f2f2f2" />
                    </c:forEach>
                    </div>
                </div>
            </div>
        </div>
        <div id="return-book-modal" class="zModal">
            <div class="return-book-content" id="return-book-content">
                <h3 style="margin-top: 0;">Confirm Return?</h3>
                Do you want to return this book?
                <div class="flex center" style="gap: 20px; margin-top: 20px;">
                    <input hidden id="transaction-id" />
                    <button class="btn-class" style="background-color: red; color: white" onclick="toggleReturnBook()"> Cancel </button>
                    <button class="btn-class" style="background-color: var(--primary); color: white" onclick="confirmReturnBook()"> Confirm </button>
                </div>
            </div>
        </div>
    </body>
</html>
