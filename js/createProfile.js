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
            document.getElementById("header-login").innerHTML = `<p>Logged in as <a href="/bbooks/profile">${ userName }</a> </p>`;
            document.getElementById("login-btn").style.display = 'none';
            document.getElementById("logout-btn").style.display = 'flex';
        }
        document.getElementById("profile-atype").value = "Mail";
    }

    if ( ssoRes ) {
        const ssoToken = window.localStorage.getItem("ssoToken");

        const idToken = JSON.parse(ssoToken);

        userName = idToken.claims.email;

        document.getElementById("header-login").innerHTML = `<p>Logged in as <a href="/bbooks/profile">${ userName }</a> </p>`;
        document.getElementById("login-btn").style.display = 'none';
        document.getElementById("logout-btn").style.display = 'flex';
        document.getElementById("profile-atype").value = "SSO";
    }

    if ( await checkProfileExists(userName) ) {

        alert("User doesnt exists");
        await doLogout();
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

    if ( !resp.ok ) {
        return false;
    }
    return true;

}

async function submitCreate() {

    const fName = document.getElementById("profile-fname").value;
    const lName = document.getElementById("profile-lname").value;
    const phone = document.getElementById("profile-phone").value;
    const email = document.getElementById("profile-email").value;
    const userName = localStorage.getItem("user");
    const authType = document.getElementById("profile-atype").value;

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
        window.location.reload();
    } else {
        alert(resp.msg);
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
