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

async function toggleReturnBook( transactionId ) {

    const node = document.getElementById('return-book-modal');
    if ( node.style.display !== 'flex' ) {
        document.getElementById("transaction-id").value = transactionId;
        node.style.display = 'flex';
    } else {
        document.getElementById("transaction-id").value = "";
        node.style.display = 'none';
    }

}

async function confirmReturnBook() {

    const transId = document.getElementById("transaction-id").value;

    const url = "http://localhost:6789/bbooks/update/transaction?transactionId="+transId;
    const rawResp = await fetch(url, {
        "method": "POST"
    })

    const resp = await rawResp.json();

    if ( resp.ok ) {
        alert("Book returned successfully");
        window.location.reload();
    } else {
        alert(resp.msg);
    }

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
