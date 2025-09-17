<html lang="en">
    <head>
        <title>Admin Login</title>
        <link type="text/css" rel="stylesheet" href="/bbooks/css/styles.css" />
        <link type="text/css" rel="stylesheet" href="/bbooks/css/login.css" />
		<script src="https://global.oktacdn.com/okta-auth-js/7.2.0/okta-auth-js.min.js" type="text/javascript"></script>
        <script src="https://cdnjs.cloudflare.com/ajax/libs/crypto-js/4.0.0/crypto-js.min.js"></script>
    </head>
    <body>
    	<div class="page-div">
    	    <jsp:include page="/components/admin-header.jsp" />
		    <div class="form-container">
		    	<div>
		    		<h3 class="removeMargin">Admin Login</h3>
		    	</div>
		        <input class="inpBox" id="login-input-uname" placeholder="Enter your username" />
		        <input class="inpBox" id="login-input-pass" placeholder="Enter your password" type="password" />
		        <div class="place-center" style="gap: 20px">
		        	<button style="background: var(--accent); color: var(--background)" class="btn-class" onclick="doAdminLogin()">Login</button>
		        </div>
		        <div class="place-center">
		        	Dont have an account?

		        	<a style="text-decoration:none; margin-left: 10px" href="/bbooks/signup" >Signup</a>
		        </div>
		    </div>
    	</div>
		<script type="text/javascript" src="/bbooks/js/auth-conf.js"></script>
		<script type="text/javascript" src="/bbooks/js/crypto.js"></script>
		<script type="text/javascript" src="/bbooks/js/admin-login.js"></script>
    </body>

</html>
