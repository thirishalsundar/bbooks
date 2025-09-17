window.onload = async function() {
    authClient = window.oktaClient;

    const loginRes = await checkLoginAuth();
    const ssoRes = await checkSsoAuth();

    if ( !loginRes && !ssoRes ) {
        window.location.href = "/bbooks/login";
        return;
    }


    let userName;

    if ( loginRes ) {
        userName = window.localStorage.getItem("user");

        if ( userName === null ) {
            document.getElementById("header-login").innerHTML = ``;
            console.log(document.getElementById("logout-btn").display);
            document.getElementById("logout-btn").style.display = 'none';
            document.getElementById("login-btn").style.display = 'none';
        } else {
            document.getElementById("header-login").innerHTML = `<p>Logged in as <a href="/bbooks/profile/view?userName=${userName}">${ userName }</a> </p>`;
            document.getElementById("login-btn").style.display = 'none';
            document.getElementById("logout-btn").style.display = 'flex';
        }
    }

    if ( ssoRes ) {
        const ssoToken = window.localStorage.getItem("ssoToken");

        const idToken = JSON.parse(ssoToken);

        userName = idToken.claims.email;

        document.getElementById("header-login").innerHTML = `<p>Logged in as <a href="/bbooks/profile/view?userName=${userName}">${ userName }</a> </p>`;
        document.getElementById("login-btn").style.display = 'none';
        document.getElementById("logout-btn").style.display = 'flex';
    }


    checkProfileExists(userName);
}


async function checkLoginAuth() {


    const userName = localStorage.getItem("user");
    const token = localStorage.getItem("token");

    if ( userName !== null && token !== null ) {

        const resp = await fetch("/bbooks/config.json");
        const jsond = await resp.json();
        const key = jsond['secretKey'];
        const decdToken = window.crypter.decrypt(token, key);

        console.log( jsond )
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
        localStorage.setItem("user", idToken.claims.email );
        localStorage.setItem("ssoToken", JSON.stringify(idToken) );
        localStorage.setItem("auth-type", "sso");

        // document.getElementById("span-name").innerText = idToken.claims.email;
        return true;
    } catch ( err ) {
        console.log("gh");
        return false;
    }

}



async function checkProfileExists( userName ) {

    const rawResp = await fetch("http://localhost:6789/bbooks/profile/hasProfile?userName="+userName, {
        headers: {
            "user": localStorage.getItem("user"),
            "token": localStorage.getItem("token")
        }
    });
    const resp = await rawResp.json();

    console.log(resp);
    if ( !resp.ok ) {
        alert("User doesnt exists");
        await doLogout();
    }

}
