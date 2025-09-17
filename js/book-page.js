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


function toggleModal( modalType, bookId ) {


    if ( modalType === 'rent' ) {
        const node = document.getElementById('rent-confirm-modal');
        if ( node.style.display !== 'flex' ) {
            node.style.display = 'flex';
        } else {
            node.style.display = 'none';
        }
    }

    if ( modalType === 'buy' ) {
        const node = document.getElementById('buy-confirm-modal');
        if ( node.style.display !== 'flex' ) {
            node.style.display = 'flex';
        } else {
            node.style.display = 'none';
        }
    }
}

async function confirmRent( bookId, amount, node ) {

    node.innerText = "Loading..."
    node.disable = true;
    const userName = localStorage.getItem("user");
    const url = "http://localhost:6789/bbooks/add/transaction";

    const reqBody = {
        bookId, userName, amount, type: "RNTB",
    }

    console.log( reqBody );

    const rawResp = await fetch(url, {
        "method": "POST",
        "body": JSON.stringify(reqBody),
    })

    console.log( rawResp);

    const resp = await rawResp.json();

    if ( resp.ok ) {
        alert("Rented successfully");
        window.location.href = "/bbooks/profile/view?userName="+userName;
        node.innerText = "Confirm"
        node.disable = false;
    } else {
        alert(resp.msg);
        node.innerText = "Confirm"
        node.disable = false;
    }

}



async function confirmBuy( bookId, amount, node ) {

    node.innerText = "Loading..."


    const userName = localStorage.getItem("user");
    const url = "http://localhost:6789/bbooks/add/transaction";

    const reqBody = {
        bookId, userName, amount, type: "BUY",
    }

    console.log( reqBody );

    const rawResp = await fetch(url, {
        "method": "POST",
        "body": JSON.stringify(reqBody),
    })

    console.log( rawResp);

    const resp = await rawResp.json();

    if ( resp.ok ) {
        alert("Bought successfully");
        node.innerText = "Confirm"
        window.location.href = "/bbooks/profile/view?userName="+userName;
    } else {
        alert(resp.msg);
        node.innerText = "Confirm"
    }

}

async function stripeRent( bookId,  node) {

    node.innerText = "Loading..."
    const url = "http://localhost:6789/bbooks/payment/initiate";

    const reqBody = {
        bookId, type: "RNTB",
    }

    console.log( reqBody );

    const rawResp = await fetch(url, {
        "method": "POST",
        "body": JSON.stringify(reqBody),
    })


    const resp = await rawResp.json();

    console.log( resp);
    if ( resp.ok ) {
        window.location.href = resp.data.redirect_url ;
        node.innerText = "Confirm"
    } else {
        alert(resp.msg);
        node.innerText = "Confirm"
    }
}
async function stripeBuy( bookId,  node) {

    node.innerText = "Loading..."
    const url = "http://localhost:6789/bbooks/payment/initiate";

    const reqBody = {
        bookId, type: "BUY",
    }

    console.log( reqBody );

    const rawResp = await fetch(url, {
        "method": "POST",
        "body": JSON.stringify(reqBody),
    })

    console.log( rawResp);

    const resp = await rawResp.json();

    if ( resp.ok ) {
        window.location.href = resp.data.redirect_url ;
        node.innerText = "Confirm"
    } else {
        alert(resp.msg);
        node.innerText = "Confirm"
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
