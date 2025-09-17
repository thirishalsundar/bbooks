<html>
    <head>
        <title>Create Profile</title>
        <link rel="stylesheet" href="/bbooks/css/styles.css" />
        <link rel="stylesheet" href="/bbooks/css/index.css" />
		<script src="https://global.oktacdn.com/okta-auth-js/7.2.0/okta-auth-js.min.js" type="text/javascript"></script>
        <script src="https://cdnjs.cloudflare.com/ajax/libs/crypto-js/4.0.0/crypto-js.min.js"></script>
		<script src="/bbooks/js/auth-conf.js"></script>
		<script src="/bbooks/js/crypto.js"></script>
		<script src="/bbooks/js/createProfile.js"></script>
    </head>
    <body>
        <div class="pageDiv">
            <jsp:include page="/components/header.jsp" />
            <div style="margin-top: 100px; gap: 10px" class="page-body" >
                <form class="flex-col" style="gap: 10px;" onSubmit="submitCreate(); return false">
                    <h3>Enter profile details</h3>
                    <input id="profile-fname" class="inpBox" placeholder="Enter first name" />
                    <input id="profile-lname" class="inpBox" placeholder="Enter last name"  />
                    <input type="tel" id="profile-phone" class="inpBox" placeholder="Enter phone"  />
                    <input type="email" id="profile-email" class="inpBox" placeholder="Enter email" />
                    <input style="cursor: not-allowed" disabled="true" id="profile-atype" class="inpBox" placeholder="Enter email" />
                    <div class="flex center">
                        <button type="submit" style="background: var(--accent); color: var(--background)" class="btn-class">Create Profile</button>
                    </div>
                </form>
            </div>
        </div>
    </body>
</html>
