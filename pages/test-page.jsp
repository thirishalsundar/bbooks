<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<html>
    <script>
        async function initiateTransaction() {

            const rawResp = await fetch("http://localhost:6789/bbooks/payment/initiate", {
                method: "POST"
            });

            const resp = await rawResp.json();

            if ( resp.ok ) {
                window.location.href = resp.data.redirect_url;
            } else {
                alert(resp.msg);
            }

        }
    </script>
    <body>
        <button onclick="initiateTransaction()"> Initiate Payment </button>
    </body>
</html>