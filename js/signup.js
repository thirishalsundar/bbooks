let authClient;


function checkLoginAuth() {


    const userName = localStorage.getItem("user");
    const token = localStorage.getItem("token");

    if ( userName !== null && token !== null ) {

        const decdToken = window.crypter.decrypt(token);
        
        console.log(decdToken === userName)
        if ( decdToken !== userName ) {
            return false;
        }

        // document.getElementById("span-name").innerText = userName;
        return true;
    } 
    
    return false;

}

async function checkSsoAuth() {

    
    const ssoToken = localStorage.getItem("ssoToken");
    if ( ssoToken !== null ) {
        
        const idToken = JSON.parse( ssoToken );
        // document.getElementById("span-name").innerText = idToken.claims.email;
        return true;
    }
    
    try {

        const data = await authClient.token.parseFromUrl();
        const { idToken } = data.tokens;
        localStorage.setItem("ssoToken", JSON.stringify(idToken) );

        // document.getElementById("span-name").innerText = idToken.claims.email;
        return true;
    } catch ( err ) {
        console.log("gh");
        return false;
    }

    // const isAuthenticated = await authClient.token.isAuthenticated();

    // return await isAuthenticated;

}

window.onload = async function() {
	
    const userName = window.localStorage.getItem("user");
    console.log(userName);
    if ( userName === null ) {
//        <p>Logged in as <span id="curr-user"></span></p>
        document.getElementById("header-login").innerHTML = ``;
        console.log(document.getElementById("logout-btn").display);
        document.getElementById("logout-btn").style.display = 'none';
        document.getElementById("login-btn").style.display = 'none';
    } else {
        document.getElementById("header-login").innerHTML = `<p>Logged in as ${ userName } </p>`;
        document.getElementById("login-btn").style.display = 'none';
        document.getElementById("logout-btn").style.display = 'flex';
    }

    authClient = window.oktaClient;

    const loginRes = await checkLoginAuth();
    if ( loginRes ) {
        window.location.href = "/bbooks/";
        return;
    }


    const ssoRes = await checkSsoAuth();
    if ( ssoRes ) {
        window.location.href = "/bbooks/";
        return;
    }

}

async function signupControl() {

    const authType = document.querySelector('input[name="auth-type"]:checked').value;
    const userName = document.getElementById("signup-input-uname").value;
	const fname = document.getElementById("signup-input-fname").value;
	const lname = document.getElementById("signup-input-lname").value;
	const phone = document.getElementById("signup-input-phone").value;
	const email = document.getElementById("signup-input-email").value;
    if (authType === "Mail") {
        await doSignup();
    } else {

        if ( fname === '' || lname === '' || phone === '' || email === '' ) {

            alert("Enter valid information");
            return;
        }
        await submitCreate(fname, lname, phone, email, userName, authType );
    }
}


async function doSignup() {

    const userName = document.getElementById("signup-input-uname").value;
    const pass = document.getElementById("signup-input-pass").value;
	const repass = document.getElementById("signup-input-repass").value;
	const fname = document.getElementById("signup-input-fname").value;
	const lname = document.getElementById("signup-input-lname").value;
	const phone = document.getElementById("signup-input-phone").value;
	const email = document.getElementById("signup-input-email").value;


	if ( userName === "" || pass === "" || pass != repass ||
	    fname === '' || lname === '' || phone === '' || email === ''
	 ) {
	
		alert("Enter valid information");
		return;
	}


    const vresp = await fetch("config.json");
    const jsond = await vresp.json();
    const key = jsond['secretKey'];

	const reqBody = {
		"userName": window.crypter.encrypt(userName, key),
        "password": window.crypter.encrypt(pass, key),
        "fname": window.crypter.encrypt(fname, key),
        "lname": window.crypter.encrypt( lname, key),
        "phone": window.crypter.encrypt(phone, key),
        "email": window.crypter.encrypt(email, key),

	}
	console.log(reqBody, userName, pass);

	const rawResp = await fetch("http://localhost:6789/bbooks/signup", {
	    "method": "POST",
	    "body": JSON.stringify(reqBody),
	})
	const resp = await rawResp.json();
	console.log(resp);

    if ( !resp.ok ) {
        alert(resp.msg);
        return;
    }

    showFactorAuth(resp);

//
//    const xhr = new XMLHttpRequest();
//
//    xhr.open("POST","", true);
//    xhr.onload = function() {
//
//        if ( this.readyState === 4 ) {
//
//        	console.log(this.responseText);
//
//            const resp = JSON.parse( this.responseText );
//
//
//            if ( this.status === 200 && resp.ok ) {
//
//                alert("Signed up successfully");
//                window.location = "http://localhost:6789/bbooks/login";
//
//            } else {
//                alert(resp.msg);
//            }
//        }
//
//    };
//    xhr.send(JSON.stringify(reqBody));
//

}

function showFactorAuth( resp ) {

    document.getElementById("factor-auth-modal").style.display = 'flex';

    const qrCode = resp.qr_code;
    const secret = resp.secret;

    document.getElementById("qr-code-img").src = qrCode;
    document.getElementById("sec-code-2fa").innerText = secret;

}

function changeAuthType( authType ) {

    if ( authType === 'sso' ) {
        document.getElementById('signup-input-pass').style.display = "none";
        document.getElementById('signup-input-repass').style.display = "none";
        document.getElementById('warning-info').style.display = 'flex';
    } else {
        document.getElementById('signup-input-uname').style.display = "flex";
        document.getElementById('signup-input-pass').style.display = "flex";
        document.getElementById('signup-input-repass').style.display = "flex";
        document.getElementById('warning-info').style.display = 'flex';
    }

}

async function submitCreate( fName, lName, phone, email, userName, authType) {


    const reqBody = {
        fName, lName, phone, email, authType, userName
    }

    console.log( reqBody );

    if ( fName === "" || lName === "" || phone === "" || email === "" || authType === "" ) {

        alert("Invalid information");
        return;
    }


    const rawResp = await fetch("http://localhost:6789/bbooks/profile/create-profile", {
        "method": "POST",
        "body": JSON.stringify(reqBody),
    });

    const resp = await rawResp.json();
    console.log( resp );
    if ( resp.ok ) {
        alert("Profile created successfully");
        window.location.href = "/bbooks/login";
    } else {
        alert(resp.msg);
    }

}

