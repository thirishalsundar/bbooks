window.onload = async function() {

    const isAdmin = await checkIsAdmin();

    if ( isAdmin ) {
        window.location.href = "/bbooks/admin/home";
        return;
    }
    const userName = window.localStorage.getItem("user");
    if ( userName === null ) {
        document.getElementById("header-login").innerHTML = ``;
        document.getElementById("logout-btn").style.display = 'none';
        document.getElementById("login-btn").style.display = 'none';
    } else {
        document.getElementById("header-login").innerHTML = `<p>Logged in as ${ userName } </p>`;
        document.getElementById("login-btn").style.display = 'none';
        document.getElementById("logout-btn").style.display = 'flex';
    }

}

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


async function doLogout() {


    localStorage.removeItem("user");
    localStorage.removeItem("token");

    if ( localStorage.getItem("ssoToken") !== null ) {
        const idToken = JSON.parse(localStorage.getItem("ssoToken"));
        authClient.signOut({
            idToken: idToken,
            postLogoutRedirectUri: "http://localhost:6789/bbooks/login",
        });
        localStorage.removeItem("ssoToken");
    }

    const logoutUrl = "http://localhost:6789/bbooks/logout";

    const rawResp = await fetch(logoutUrl, {
        "method": "POST"
    })

    const resp = await rawResp.json();

    if ( resp.ok ) {
        alert("You have been logged out");
    } else {
        alert(resp.msg);
    }
    window.location.reload();


}

async function doAdminLogin() {


    const userName = document.getElementById("login-input-uname").value;
    const pass = document.getElementById("login-input-pass").value;

    const kresp = await fetch("/bbooks/config.json");
    const jsond = await kresp.json();
    const key = jsond['secretKey'];


	const reqBody = {
		"userName": window.crypter.encrypt(userName, key),
        "password": window.crypter.encrypt(pass, key),
	};


	const rawResp = await fetch("http://localhost:6789/bbooks/admin/login", {
	    "method": "POST",
	    "body": JSON.stringify(reqBody),
	});

	const resp = await rawResp.json();

	if ( resp.ok ) {
        alert("Logged in successfully");
        localStorage.setItem("user", userName);
        localStorage.setItem("token", resp.data);
        localStorage.setItem("auth-type", "mail");
        console.log( resp );
        window.location = "http://localhost:6789/bbooks/admin/home";
	} else {
	    alert(resp.msg);
	}
}