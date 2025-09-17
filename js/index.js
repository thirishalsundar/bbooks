window.onload = async function() {


    authClient = window.oktaClient;

    const loginRes = await checkLoginAuth();
    const ssoRes = await checkSsoAuth();

    if ( !loginRes && !ssoRes ) {
        window.location.href = "/bbooks/login";
        return;
    }

    const isAdmin = await checkIsAdmin();
    if ( loginRes && isAdmin ) {
        window.location.href = "/bbooks/admin/home";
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

    showBooks('all');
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

function BookComp( book ) {

    return `
        <a href="/bbooks/book?id=${book.id}">
            <div class="book-medium">
                <img height="200" src='${ book.image_url }' />
                <p style="margin-top: 10px;">
                    ${ book.name }
                </p>
                <p style="color: gray">
                    by ${ book.author }
                </p>
            </div>
        </a>
    `
}

function renderBooks( allbooks ) {

    if ( !allbooks || allbooks.length === 0 || allbooks === null ) {
        document.getElementById("books-list").innerHTML = "No books found in this category";
        return;
    }

    const booksHtml = allbooks.map( book => BookComp( book ) ).join("");
    document.getElementById("books-list").innerHTML = booksHtml;
}

async function showBooks( bookType ) {

    let qUrl = "http://localhost:6789/bbooks/fetch/books";

    if ( bookType && bookType !== 'all' ) {
        qUrl += "?type="+bookType;
    }
    document.querySelectorAll(".cat-item").forEach( it => {
        it.classList.remove('cat-selected');
    });
    document.getElementById("cat-"+bookType).classList.add('cat-selected');

    const resp = await fetch(qUrl);
    const data = await resp.json();

    // console.log(data);

    renderBooks( data.data );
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

