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
                    <a class="btn-class route-button selected-route" style="text-decoration: none" href="/bbooks/admin/home/books">Books</a>
                    <a class="btn-class route-button" style="text-decoration: none" href="/bbooks/admin/home/transactions">Transactions</a>
                    <a class="btn-class route-button" style="text-decoration: none" href="/bbooks/admin/home/users">Users</a>
                </div>
                <div class="flex place-between align-center" style="width: 100%;">
                    <h3 class="removeMargin" >Book Manager</h3>
                    <button class="btn-class" style="background-color: var(--primary); color: var(--background);" onclick="toggleModal('add')">Add Book</button>
                </div>
                <hr style="width: 100%;" />
                <div style="width: 100%;" id="book-list" class="book-list">
                <table style="width: 100%;">
                    <tr>
                        <th >
                            ID
                        </th>
                        <th >
                            Name
                        </th>
                        <th>
                            Image URL
                        </th>
                        <th>
                            Genre
                        </th>
                        <th>
                            Author
                        </th>
                        <th>
                            Rent Cost
                        </th>
                        <th>
                            Buy Cost
                        </th>
                        <th>
                            In Stock
                        </th>
                    </tr>
                <c:forEach items="${books}" var="book">
                    <tr>
                        <td id="book-id-${book.id}">
                            ${ book.id }
                        </td>
                        <td id="book-name-${book.id}" class="book-title" onclick="toggleModal( 'edit', ${book.id})">
                            ${ book.name }
                        </td>
                        <td id="book-imageUrl-${book.id}"  class="text-ellipsis">
                            <a href=${book.image_url} target="blank">
                                ${ book.image_url }
                            </a>
                        </td>
                        <td id="book-category-${book.id}" >
                            ${ book.category }
                        </td>
                        <td id="book-author-${book.id}" >
                            ${ book.author }
                        </td>
                        <td id="book-rentCost-${book.id}" >
                            ${ book.rent_cost }
                        </td>
                        <td id="book-buyCost-${book.id}" >
                            ${ book.buy_cost }
                        </td>
                        <td id="book-noInstock-${book.id}" >
                            ${ book.no_instock }
                        </td>
                    </tr>
                </c:forEach>

                </table>
                </div>
            </div>
        </div>
        <div id="add-book-modal" class="zModal">
            <div class="add-book-content" id = "edit-book-content">
                <h3>Add New Book:</h3>
                <div class="flex-col" style="gap: 10px;">
                    <input id="new-book-name" class="inpBox" placeholder="Enter name" />
                    <select id="new-book-category" class="inpBox" >
                        <option value="fantasy" >Fantasy</option>
                        <option value="fiction" selected>Fiction</option>
                        <option value="horror">Horror</option>
                        <option value="romance">Romance</option>
                        <option value="manga">Manga</option>
                        <option value="informative">Informative</option>
                    </select>
                    <input id="new-book-rent" class="inpBox" placeholder="Enter rent cost" type="number" />
                    <input id="new-book-buy" class="inpBox" placeholder="Enter buy cost"  type="number" />
                    <input id="new-book-desc" class="inpBox" placeholder="Enter description" />
                    <input id="new-book-author" class="inpBox" placeholder="Enter author" />
                    <input id="new-book-instock" class="inpBox" placeholder="Enter no instock" type="number" />
                    <input id="new-book-image" class="inpBox" placeholder="Enter image url" />
                </div>
                <div class="flex place-end" style="margin-top: 10px; gap: 10px;">
                    <button style="background-color: red; color: var(--background)" class="btn-class" onclick="toggleModal('add', null)">Cancel</button>
                    <button style="background-color: var(--primary); color: var(--background)" class="btn-class" onclick="confirmAddBook()">Confirm</button>
                </div>
            </div>
        </div>
        <div id="edit-book-modal" class="zModal">
            <div class="edit-book-content" id = "edit-book-content">
                <h3>Edit Book Details:</h3>
                <div class="edit-book-form" id="edit-book-form">
                    <div class="flex-col" style="justify-content: space-evenly; gap: 30px;">
                        <p class="removeMargin">Book Count:</p>
                        <p class="removeMargin">Book Buy Cost:</p>
                        <p class="removeMargin">Book Rent Cost:</p>
                    </div>
                    <div class="flex-col" style="gap: 20px;">
                        <input type="number" class="inpBox" id="edit-book-count"></input>
                        <input type="number" class="inpBox" id="edit-buy-cost"></input>
                        <input type="number" class="inpBox" id="edit-rent-cost"></input>
                    </div>
                    <input id="selected-book-id" hidden />
                </div>
                <div class="flex place-end" style="margin-top: 10px; gap: 10px;">
                    <button style="background-color: red; color: var(--background)" class="btn-class" onclick="toggleModal('edit', null)">Cancel</button>
                    <button style="background-color: var(--primary); color: var(--background)" class="btn-class" onclick="confirmEdit()">Confirm Edit</button>
                </div>
            </div>
        </div>
    </body>
</html>
