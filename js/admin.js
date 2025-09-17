window.onload = async function() {

    const isAdmin = await checkIsAdmin();
    if ( !isAdmin ) {
        await doLogout();
        window.location.href = "http://localhost:6789/bbooks/"
        return;
    }

    const userName = window.localStorage.getItem("user");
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

function toggleModal( modalType, bookId ) {


    let node;
    if ( modalType === 'edit' ) {
        node = document.getElementById("edit-book-modal");
        if ( node.style.display !== 'flex' ) {
            document.getElementById("selected-book-id").value = bookId;
            document.getElementById("edit-book-count").value = document.getElementById("book-noInstock-"+bookId).innerText;
            document.getElementById("edit-buy-cost").value = document.getElementById("book-buyCost-"+bookId).innerText;
            document.getElementById("edit-rent-cost").value = document.getElementById("book-rentCost-"+bookId).innerText;

            node.style.display = 'flex';
        } else {
            node.style.display = 'none';
        }
    } else if ( modalType === 'add' ) {
        node = document.getElementById("add-book-modal");
        if ( node.style.display !== 'flex' ) {
            node.style.display = 'flex';
        } else {
            node.style.display = 'none';
        }
    }
}

async function confirmEdit() {

    const bookId = document.getElementById("selected-book-id").value;
    const url = "http://localhost:6789/bbooks/admin/update?bookId="+bookId;

    const noInstock = document.getElementById("edit-book-count").value;
    const buyCost = document.getElementById("edit-buy-cost").value;
    const rentCost = document.getElementById("edit-rent-cost").value;

    if ( rentCost < 1 || buyCost < 1 || noInstock < 0 ) {
        alert("Cost and count of items cannot be too low");
        return;
    }



    const reqBody = {
        noInstock,
        buyCost,
        rentCost
    };

    console.log(url, reqBody);

    const rawResp = await fetch(url, {
        "method": "POST",
        "body": JSON.stringify(reqBody),
    });

    const resp = await rawResp.json();

    if ( resp.ok ) {
        alert(resp.msg);
        window.location.reload();
        return;
    } else {
        alert(resp.msg);
    }

}

async function confirmAddBook() {

    const name = document.getElementById("new-book-name").value;
    const category = document.getElementById("new-book-category").value;
    const rentCost = document.getElementById("new-book-rent").value;
    const buyCost = document.getElementById("new-book-buy").value;
    const description = document.getElementById("new-book-desc").value;
    const author = document.getElementById("new-book-author").value;
    const instock = document.getElementById("new-book-instock").value;
    const image = document.getElementById("new-book-image").value;

    if ( name === "" || category === "" || rentCost === "" || buyCost === "" || description === "" || author === "" || instock === "" || image === "" ) {
        alert("Enter valid information");
        return;
    }

    if ( rentCost < 1 || buyCost < 1 || instock < 0 ) {
        alert("Cost and count of items cannot be too low");
        return;
    }

    const reqBody = {
        name, category, rentCost, buyCost, description, author, instock, image
    };

    const url = "http://localhost:6789/bbooks/admin/add";

    const rawResp = await fetch(url, {
        "method": "POST",
        "body": JSON.stringify(reqBody),
    })

    const resp = await rawResp.json();


    if ( resp.ok ) {
        alert(resp.msg);
        window.location.reload();
    } else {
        alert(resp.msg);
    }
}




