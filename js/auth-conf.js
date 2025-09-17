var baseOktaURL = "https://dev-46539962.okta.com"; 
var appClientID = "0oaejiit7bUQMDsjC5d7"; 


const oktaConf = new OktaAuth({
  url: baseOktaURL,
  clientId: appClientID,
  redirectUri: "http://localhost:6789/bbooks",
  issuer: baseOktaURL , 
  scopes: ['openid', 'profile', 'email']
});

window.oktaClient = oktaConf;
