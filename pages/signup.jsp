<html>
    <head>
        <title>Signup Page</title>
        <link type="text/css" rel="stylesheet" href="/bbooks/css/styles.css" />
        <link type="text/css" rel="stylesheet" href="/bbooks/css/login.css" />
		<script src="https://global.oktacdn.com/okta-auth-js/7.2.0/okta-auth-js.min.js" type="text/javascript"></script>
        <script src="https://cdnjs.cloudflare.com/ajax/libs/crypto-js/4.0.0/crypto-js.min.js"></script>
    </head>
    <body>
    	<div class="page-div">
    	    <jsp:include page="/components/header.jsp" />
		    <div class="form-container" style="margin-top: 10%;">
		    	<div>
		    		<h3 class="removeMargin" >Signup</h3>
		    	</div>
		        <input class="inpBox" id="signup-input-uname" placeholder="Enter your username" />
		        <p class="removeMargin" style="color: gray; margin-left: 10px; display: none; font-size: 10px;" id="warning-info">Use the same username as your sso username</p>
		        <input class="inpBox" id="signup-input-pass" placeholder="Enter your password" type="password" />
		        <input class="inpBox" id="signup-input-repass" placeholder="Re-enter your password" type="password" />
                <input class="inpBox" id="signup-input-fname" placeholder="Enter first name" />
                <input class="inpBox" id="signup-input-lname" placeholder="Enter last name"  />
                <input class="inpBox" id="signup-input-phone" type="tel"  placeholder="Enter phone"  />
                <input class="inpBox" id="signup-input-email" type="email" placeholder="Enter email" />
                <div class="flex" style="gap: 20px;">
                    <input name="auth-type" type="radio" value="Mail" id="Mail" checked onclick="changeAuthType('mail')" />
                    <label for="Mail" >Basic auth</label>
                    <input name="auth-type" type="radio" value="SSO" id="SSO"  onclick="changeAuthType('sso')" />
                    <label for="SSO" >SSO auth</label>
                </div>
		        <div class="place-center">
		        	<button style="background: var(--accent); color: var(--background)" class="btn-class" onclick="signupControl()">Signup</button>
		        </div>
		        <div class="place-center">
		        	Have an account already?
		        	<a style="text-decoration:none; margin-left: 10px" href="/bbooks/login" >Login</a>
		        </div>
		    </div>
    	</div>
    	<div id="factor-auth-modal" class="zModal">
    	    <div class="factor-auth-content">
    	        <h3>2FA Configs</h3>
    	        <img height="200" id="qr-code-img" src="data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAV4AAAFeAQAAAADlUEq3AAADMElEQVR4Xu2aQXYiMQxElZcFS47QR+Fo5mh9lD4Cyyx4aPRLbjDEZDLrkRbpYH/3olKyZBPz38fVXkd+iILHKHiMgscoeIz/A76ZIj4cfW32+XV0P39czZZ4+JcmPwuewvzm5xvUaoJXEcvaNNiRgidwaHkCDqDFWHxi8LiF+K5HwT/Cfj14jGPKxT3kxqKoXvDf4JsdPLwZA76dAvYLqr/RueAOA3S4fVwPQVl8usQbQvXX7C54gE2hfFaSPz80WfAU7pHTbghsTQKnYfco+DF91/lwWehdYmOM/VH5HE41ljqdDE4teApTPpTWZHf4MQRu4dvcEZG7wRY8ga0L7JcFU7KUB220qvJqT3+Ugh8wlffk2cm0XIPcttDQMMeLCp7BqTNbIY8ox4Ipxy7D6n0FT2BPZdkfLVuYMKUKMKc2pgedC36CVT40gEXlVMEbS41Nc+hkCh7gFFgDMe3ZP+NUBsO+Ec+1u+Adls7WozGwce7NUxs12odOpuBneC8m7I8hN9mtbRKYvkZUwd9hndqCorTsa1ydzNp6XzNmd8EDTKNH0/IVi1puhZbdn2rKlplf8AxG2bOOuFl5N63h1NaXMljwDJakFBMe6U3LmwNZNN9X8ATuZ1taZUy5LyXJTXIPNaXgEXYq78mZ9lV74KZrlhQYnc8PnQse4SG7Q1kkVXarwkj8sZMp+BtszVNuLqo27pJd91Xqa9qLzgXvFu2nNjZGmTKVpQnkco9cf5Tjgkf4xi2UUUWMFsaU5P3KABjx850Fv8Ap8FlyGxSwpnuNThcXPIHpXfIRG6Ni1Y6oTzLs4OeCBxgRye68HbhTDEKY7FvwDIZaWIPO+S2acv2oJNfS0aIFP+Cucx42KC3ASvLo/pBZ91UFT+AevXxQWiKkLBcIcmrBc7hrmcpGqCo7t3p6A4Wm4DewJE1vsj8K5tRm+Fb2LfgdjDfPu7Lq/to9yVkDWvB7+JYHtKCiKluH1d7wKPgHWN7cner8b4/fl45tT8EjHD+i8n4qrTFlyG36OhKKLufbVlBwwgxSgPOUYRJYO2IvNOukABUM/NsoeIyCxyh4jILHKHiMf4P/AKMlLniFygUIAAAAAElFTkSuQmCC" />
    	        <p class="removeMargin">Your secret:</p>
    	        <p style="font-size: 14px;background: gray; color: white; border-radius: 5px; padding: 2px;" id="sec-code-2fa" class="removeMargin">BP26TDZUZ5SVPZJRIHCAUVREO5EWMHHV</p>
    	        <p style="font-size: 10px; margin-top: 5px;" class="removeMargin">Save the above details to login later</p>
    	        <a class="btn-class" style="background: var(--accent); color: var(--background); text-decoration: none; margin-top: 10px;" href="/bbooks/login">Finish</a>
    	    </div>
    	</div>

		<script type="text/javascript" src="/bbooks/js/auth-conf.js"></script>
		<script type="text/javascript" src="/bbooks/js/crypto.js"></script>
		<script type="text/javascript" src="/bbooks/js/signup.js"></script>
    </body>
</html>
