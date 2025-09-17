
function encrypt( plainText, key ) {

    const secretKey = CryptoJS.enc.Utf8.parse(key);

    const encryptedBytes = CryptoJS.AES.encrypt(plainText, secretKey, { mode: CryptoJS.mode.ECB });
    return encryptedBytes.toString();
}


function decrypt( encdText, key ) {
    

    const secretKey = CryptoJS.enc.Utf8.parse(key);

    const decBytes = CryptoJS.AES.decrypt({
        ciphertext: CryptoJS.enc.Base64.parse(encdText)
    }, secretKey, { mode: CryptoJS.mode.ECB });

    return decBytes.toString(CryptoJS.enc.Utf8);
}



window.crypter = { encrypt, decrypt };
