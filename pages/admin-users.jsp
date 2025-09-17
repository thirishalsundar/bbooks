<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<html>
    <head>
        <title>Admin - bbooks</title>
        <link rel="stylesheet" href="/bbooks/css/styles.css" />
        <link rel="stylesheet" href="/bbooks/css/index.css" />
        <link rel="stylesheet" href="/bbooks/css/admin.css" />
		<script src="https://global.oktacdn.com/okta-auth-js/7.2.0/okta-auth-js.min.js" type="text/javascript"></script>
        <script src="https://cdnjs.cloudflare.com/ajax/libs/crypto-js/4.0.0/crypto-js.min.js"></script>
		<script src="/bbooks/js/auth-conf.js"></script>
		<script src="/bbooks/js/crypto.js"></script>
        <script src="/bbooks/js/admin.js"></script>
    </head>
    <body>
        <div class="pageDiv">
            <jsp:include page="/components/admin-header.jsp" />
            <div style="margin: 40px 25%;" class="page-body" >
                <div class="flex route-buttons" style="gap: 20px;">
                    <a class="btn-class route-button " style="text-decoration: none" href="/bbooks/admin/home/books">Books</a>
                    <a class="btn-class route-button" style="text-decoration: none" href="/bbooks/admin/home/transactions">Transactions</a>
                    <a class="btn-class route-button selected-route" style="text-decoration: none" href="/bbooks/admin/home/users">Users</a>
                </div>
                <div class="flex place-between align-center" style="width: 100%;">
                    <h3 class="removeMargin" >Transactions</h3>
                </div>
                <hr style="width: 100%;" />
                <div style="width: 100%;" id="book-list" class="book-list">
                <table style="width: 100%">
                    <tr>
                        <th>
                            ID
                        </th>
                        <th >
                            User Name
                        </th>
                        <th>
                            Email
                        </th>
                        <th>
                            Auth type
                        </th>
                        <th>
                            No of transactions
                        </th>
                        <th>
                            Total expense
                        </th>
                    </tr>
                <c:forEach items="${users}" var="user">
                    <tr>
                        <td>${ user.id }</td>
                        <td>
                            <a href="/bbooks/admin/user?userName=${user.username}">${ user.username }</a>
                        </td>
                        <td>${ user.email }</td>
                        <td>${ user.auth_type }</td>
                        <td>${ no_of_transacts[user.username]}</td>
                        <td>${ money_spent[user.username] }</td>
                    </tr>
                </c:forEach>
                </table>
                </div>
            </div>
        </div>
    </body>
</html>
