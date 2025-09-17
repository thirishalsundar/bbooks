<%@page
    import = "models.Book"
%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<html>
    <head>
        <title>${book.name}</title>
        <link rel="stylesheet" href="/bbooks/css/book-page.css" />
        <link rel="stylesheet" href="/bbooks/css/styles.css" />
		<script src="https://global.oktacdn.com/okta-auth-js/7.2.0/okta-auth-js.min.js" type="text/javascript"></script>
        <script src="https://cdnjs.cloudflare.com/ajax/libs/crypto-js/4.0.0/crypto-js.min.js"></script>
		<script src="/bbooks/js/auth-conf.js"></script>
		<script src="/bbooks/js/crypto.js"></script>
        <script src="/bbooks/js/book-page.js"></script>
    </head>
    <body>
        <div class="page-body">
            <jsp:include page="/components/header.jsp" />
            <div class="book-page-container">
                <div class="book-image-dets">
                    <div class="flex-col" style="align-items: center; gap: 10px;">
                        <img height="300"  src=${ book.image_url } />
                        <div class="flex" style="align-items: center; text-align: center; gap: 10px;">
                            <p class="removeMargin" style="color: ${ book.no_instock > 0 ? 'green': 'red' }"> ${ book.no_instock > 0 ? 'In stock': 'Out of stock'}, </p>
                            <p class="removeMargin" style="color: gray;">Available: <span style="font-weight: bold; color: ${ book.no_instock > 0 ? 'green': 'red'}">${book.no_instock}</span></p>
                        </div>
                    </div>
                    <div class="flex-col" style="justify-content: space-between; max-width: 30%; gap: 10px;">
                        <div class="flex place-between">
                            <p class="removeMargin" style="font-size: x-large">
                                ${ book.name } <span style="color: var(--accent); font-size: medium">from ${ book.author }</span>
                            </p>
                        </div>
                        <p class="removeMargin" style="color: gray; overflow: hidden">
                            ${ book.description}
                        </p>
                        <div class="flex place-end" style="gap: 10px;">
                            <button ${ book.no_instock <= 0 ? 'disabled': ''} class="btn-class" style="font-size: medium; ${ book.no_instock > 0 ? 'background: var(--primary);  color: var(--background)' : 'cursor: not-allowed;' }" onclick="toggleModal('rent', ${book.id})">
                                Rent at Rs. ${ book.rent_cost }
                            </button>
                            <button ${ book.no_instock <= 0 ? 'disabled': ''} class="btn-class" style="font-size: medium; ${ book.no_instock > 0 ? 'background:  var(--secondary);  color: var(--background)' : 'cursor: not-allowed;'} " onclick="toggleModal('buy', ${book.id})">
                                Buy at Rs. ${ book.buy_cost }
                            </button>
                        </div>
                    </div>
                </div>
                <p style="font-size: large">More on ${ book.category }</p>
                <div class="suggested-books" >
                <c:forEach items="${category_books}" var="sug_book">
                <c:if test="${ sug_book.name != book.name }">
                    <a href="/bbooks/book?id=${sug_book.id}">
                    <div class="book-medium">
                        <img height="200" src="${ sug_book.image_url }" />
                        ${ sug_book.name }
                    </div>
                    </a>
                </c:if>
                </c:forEach>
                </div>
            </div>
        </div>
    </body>
        <div id="rent-confirm-modal" class="zModal">
            <div class="rent-confirm-content" id="rent-confirm-content">
                <h3 style="margin-top: 0;">Confirm Rent?</h3>
                Do you want to confirm rent for Rs. ${book.rent_cost}?
                <div class="flex center" style="gap: 20px; margin-top: 20px;">
                    <button class="btn-class" style="background-color: red; color: white" onclick="toggleModal('rent', ${book.id})"> Cancel </button>
                    <button class="btn-class" style="background-color: var(--primary); color: white" onclick="stripeRent(${book.id}, this)"> Confirm </button>
                </div>
            </div>
        </div>
        <div id="buy-confirm-modal" class="zModal">
            <div class="buy-confirm-content" id="buy-confirm-content">
                <h3 style="margin-top: 0;">Confirm Buy?</h3>
                Do you want to confirm buy for Rs. ${book.buy_cost}?
                <div class="flex center" style="gap: 20px; margin-top: 20px;">
                    <button class="btn-class" style="background-color: red; color: white" onclick="toggleModal('buy', ${book.id})"> Cancel </button>
                    <button class="btn-class" style="background-color: var(--primary); color: white" onclick="stripeBuy(${book.id}, this)"> Confirm </button>
                </div>
            </div>
        </div>
</html>
