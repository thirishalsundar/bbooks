<html>
    <head>
        <title>Home - bbooks</title>
        <link rel="stylesheet" href="/bbooks/css/styles.css" />
        <link rel="stylesheet" href="/bbooks/css/index.css" />
		<script src="https://global.oktacdn.com/okta-auth-js/7.2.0/okta-auth-js.min.js" type="text/javascript"></script>
        <script src="https://cdnjs.cloudflare.com/ajax/libs/crypto-js/4.0.0/crypto-js.min.js"></script>
		<script src="/bbooks/js/auth-conf.js"></script>
		<script src="/bbooks/js/crypto.js"></script>
        <script src="/bbooks/js/index.js"></script>
    </head>
    <body>
        <div class="pageDiv">
            <jsp:include page="components/header.jsp" />
            <div style="margin-top: 20px" class="page-body" >
                <div class="categories-grid">
                    <div id="cat-all" class="cat-item cat-selected" onclick="showBooks('all')">
                        <p>All</p>
                    </div>
                    <div id="cat-fiction" class="cat-item" onclick="showBooks('fiction')">
                        <p>Fiction</p>
                    </div>
                    <div id="cat-horror" class="cat-item" onclick="showBooks('horror')">
                        <p>Horror</p>
                    </div>
                    <div id="cat-fantasy" class="cat-item" onclick="showBooks('fantasy')">
                        <p>Fantasy</p>
                    </div>
                    <div id="cat-romance" class="cat-item" onclick="showBooks('romance')">
                        <p>Romance</p>
                    </div>
                    <div id="cat-manga" class="cat-item" onclick="showBooks('manga')">
                        <p>Manga</p>
                    </div>
                    <div id="cat-informative" class="cat-item" onclick="showBooks('informative')">
                        <p>Informative</p>
                    </div>
                </div>
                <div class="flex" style="margin-bottom: 10px">
                    <p style="font-size: x-large; margin: 10px 0px;">Books</p>
                </div>
                <div id="books-list" class="books-list">
                </div>
            </div>
        </div>
    </body>
</html>
