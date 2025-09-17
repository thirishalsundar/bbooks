let authClient;


async function checkIsAdmin() {

    const userName = localStorage.getItem("user");
    const token = localStorage.getItem("token");


    if ( userName !== null && token !== null ) {
        const resp = await fetch("/bbooks/config.json");
        const jsond = await resp.json();
        const key = jsond['secretKey'];
        const decdToken = window.crypter.decrypt(token, key);

        if ( decdToken !== userName ) {
            return false;
        }

        const headers = {
            "user": userName,
            "token": token
        }
        const rawResp = await fetch("http://localhost:6789/bbooks/admin/check", {
            "headers": headers
        })

        const adminResp = await rawResp.json();

        console.log( adminResp );

        return adminResp.ok;
    }

    return false;

}

async function checkLoginAuth() {


    const userName = localStorage.getItem("user");
    const token = localStorage.getItem("token");

    if ( userName !== null && token !== null ) {

        const resp = await fetch("config.json");
        const jsond = await resp.json();
        const key = jsond['secretKey'];
        const decdToken = window.crypter.decrypt(token, key);
        
        console.log(decdToken === userName)
        if ( decdToken !== userName ) {
            return false;
        }
        return true;
    } 
    
    return false;

}

async function checkSsoAuth() {

    
    const ssoToken = localStorage.getItem("ssoToken");
    if ( ssoToken !== null ) {
        
        const idToken = JSON.parse( ssoToken );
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
    const isAdmin = await checkIsAdmin();
    if ( isAdmin ) {
        window.location.href = "/bbooks/admin/home";
        return;
    }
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



async function doLogin() {

    const userName = document.getElementById("login-input-uname").value;
    const pass = document.getElementById("login-input-pass").value;

    const vresp = await fetch("config.json");
    const jsond = await vresp.json();
    const key = jsond['secretKey'];

	const reqBody = {
		"userName": window.crypter.encrypt(userName, key), 
        "password": window.crypter.encrypt(pass, key),
	};



	const rawResp = await fetch("http://localhost:6789/bbooks/login", {
	    "method": "POST",
	    "body": JSON.stringify(reqBody),
	});

	const resp = await rawResp.json();
	if ( !resp.ok ) {
	    alert(resp.msg);
	    return;
	}
//    alert("Logged in successfully");
//    localStorage.setItem("user", userName);
//    localStorage.setItem("token", resp.token);
//    localStorage.setItem("auth-type", "mail");
//    window.location = "http://localhost:6789/bbooks";

    toggleTotp(userName);
}

function toggleTotp( userName ) {

    document.getElementById("curr-user").value = userName;
    const node = document.getElementById("otp-modal");
    if ( node.style.display !== 'flex' ) {
        node.style.display = 'flex';
    } else {
        node.style.display = 'none';
    }
}

async function submitFactor() {

    const userName = document.getElementById("curr-user").value;
    const otpFromUser = document.getElementById("totp-input").value;

    if ( userName === "" || otpFromUser.length !== 6 ) {
        alert("Entered code is not valid");
        return;
    }

    const url = `http://localhost:6789/bbooks/totp?userName=${userName}&otp=${otpFromUser}`;

    try {
        const rawResp = await fetch(url, {
            "method": "GET"
        });

        const resp = await rawResp.json();

        if ( resp.ok ) {
            alert("Logged in successfully");
            localStorage.setItem("user", userName);
            localStorage.setItem("token", resp.token);
            localStorage.setItem("auth-type", "mail");
            window.location = "http://localhost:6789/bbooks";
        } else {
            alert(resp.msg);
            return;
        }
    } catch ( err ) {
        console.log(err);
        alert(err);
        return;
    }



}

async function doSsoLogin() {

    
    const resp = await authClient.token.getWithRedirect({ responseType: ['id-token'] });

    console.log(resp);
    
}





