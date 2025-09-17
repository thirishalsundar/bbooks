<html lang="en">
    <head>
        <title>Login Page</title>
        <link type="text/css" rel="stylesheet" href="/bbooks/css/styles.css" />
        <link type="text/css" rel="stylesheet" href="/bbooks/css/login.css" />
		<script src="https://global.oktacdn.com/okta-auth-js/7.2.0/okta-auth-js.min.js" type="text/javascript"></script>
        <script src="https://cdnjs.cloudflare.com/ajax/libs/crypto-js/4.0.0/crypto-js.min.js"></script>
    </head>
    <body>
    	<div class="page-div">
    	    <jsp:include page="/components/header.jsp" />
		    <div class="form-container">
		    	<div>
		    		<h3 class="removeMargin">Login</h3>
		    	</div>
		        <input class="inpBox" id="login-input-uname" placeholder="Enter your username" />
		        <input class="inpBox" id="login-input-pass" placeholder="Enter your password" type="password" />
		        <div class="place-center" style="gap: 20px">
		        	<button style="background: var(--accent); color: var(--background)" class="btn-class" onclick="doLogin()">Login</button>
		        	<button style="background: var(--accent); color: var(--background)" class="btn-class" onclick="doSsoLogin()">Login with SSO</button>
		        </div>
		        <div class="place-center">
		        	Dont have an account? 
		     
		        	<a style="text-decoration:none; margin-left: 10px" href="/bbooks/signup" >Signup</a>
		        </div>
		    </div>
    	</div>
    	<div id="otp-modal" class="zModal">
    	    <div class="otp-content" id="otp-content">
                <h3 style="margin-top: 0">Enter totp</h3>
                <input id="totp-input" type="number" class="inpBox" placeholder="Enter google auth code" />
                <input id="curr-user" hidden />
                <button style="background: var(--accent); color: white;" class="btn-class" onclick="submitFactor()">Submit</button>
    	    </div>
    	</div>
		<script type="text/javascript" src="/bbooks/js/auth-conf.js"></script>
		<script type="text/javascript" src="/bbooks/js/crypto.js"></script>
		<script type="text/javascript" src="/bbooks/js/login.js"></script>
    </body>
    
</html>
