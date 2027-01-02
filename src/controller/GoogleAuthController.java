
package controller;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.awt.Desktop;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.RSAPublicKeySpec;
import java.math.BigInteger;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class GoogleAuthController {

    private static final String CLIENT_ID =
            "315264688449-bap0q6a3cbio9p1bqid1nfuukl0e2qn7.apps.googleusercontent.com";

    private static final String AUTH_URL =
            "https://accounts.google.com/o/oauth2/v2/auth";

    private static final String TOKEN_URL =
            "https://oauth2.googleapis.com/token";

    private static final String CERTS_URL =
            "https://www.googleapis.com/oauth2/v3/certs";

    private final HttpClient httpClient = HttpClient.newHttpClient();

    public void authenticate(
            Consumer<GoogleIdentity> onSuccess,
            Consumer<String> onError) {

        Thread authThread = new Thread(() -> {
            try {
                System.out.println("AUTHENTICATION THREAD STARTED");

                GoogleIdentity identity = performAuthentication();

                onSuccess.accept(identity);

            } catch (Exception e) {
                e.printStackTrace();
                onError.accept(e.getMessage());
            }
        }, "Google-OAuth");

        authThread.setDaemon(false);
        authThread.start();
    }

    private GoogleIdentity performAuthentication() throws Exception {

        SecureRandom random = new SecureRandom();

        String state = randomValue(random);
        String nonce = randomValue(random);
        String verifier = randomValue(random);

        String challenge = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(
                        MessageDigest.getInstance("SHA-256")
                                .digest(verifier.getBytes(StandardCharsets.UTF_8))
                );

        try (ServerSocket server = new ServerSocket(
                0, 1, InetAddress.getByName("127.0.0.1"))) {

            server.setSoTimeout(180000);

            int port = server.getLocalPort();
            String redirectUri = "http://127.0.0.1:" + port + "/";

            String authorizationUrl = AUTH_URL
                    + "?client_id=" + encode(CLIENT_ID)
                    + "&redirect_uri=" + encode(redirectUri)
                    + "&response_type=code"
                    + "&scope=" + encode("openid email profile")
                    + "&state=" + encode(state)
                    + "&nonce=" + encode(nonce)
                    + "&code_challenge=" + encode(challenge)
                    + "&code_challenge_method=S256"
                    + "&prompt=select_account";

            if (!Desktop.isDesktopSupported()) {
                throw new Exception("Desktop browser is unavailable.");
            }
            
            
            System.out.println("OPENING GOOGLE AUTHORIZATION PAGE");
            System.out.println(authorizationUrl);
            Desktop.getDesktop().browse(URI.create(authorizationUrl));
            System.out.println("BROWSER LAUNCH REQUEST SENT");

            String code;

            try (var socket = server.accept()) {

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                socket.getInputStream(),
                                StandardCharsets.UTF_8
                        )
                );

                String requestLine = reader.readLine();

                if (requestLine == null || !requestLine.startsWith("GET ")) {
                    throw new Exception("Invalid Google callback.");
                }

                String target = requestLine.split(" ")[1];

                URI callbackUri = URI.create(
                        "http://127.0.0.1" + target
                );

                Map<String, String> parameters =
                        parseQuery(callbackUri.getRawQuery());

                if (!state.equals(parameters.get("state"))) {
                    throw new Exception("OAuth state verification failed.");
                }

                if (parameters.containsKey("error")) {
                    throw new Exception("Google sign-in was cancelled or denied.");
                }

                code = parameters.get("code");

                if (code == null || code.isBlank()) {
                    throw new Exception("Google authorization code missing.");
                }

                byte[] response = (
                        "<html><body><h2>Google sign-in received.</h2>"
                        + "<p>You may return to the application.</p>"
                        + "</body></html>"
                ).getBytes(StandardCharsets.UTF_8);

                socket.getOutputStream().write((
                        "HTTP/1.1 200 OK\r\n"
                        + "Content-Type: text/html; charset=UTF-8\r\n"
                        + "Content-Length: " + response.length + "\r\n"
                        + "Connection: close\r\n\r\n"
                ).getBytes(StandardCharsets.UTF_8));

                socket.getOutputStream().write(response);
                socket.getOutputStream().flush();
            }

            return exchangeAndVerify(code, verifier, nonce, redirectUri);
        }
    }

    private GoogleIdentity exchangeAndVerify(
            String code,
            String verifier,
            String nonce,
            String redirectUri) throws Exception {
        
        String clientSecret = System.getenv("GOOGLE_OAUTH_CLIENT_SECRET");

        if (clientSecret == null || clientSecret.isBlank()) {
            throw new Exception("Google OAuth client secret environment variable is missing.");
        }
        
        String form = "code=" + encode(code)
            + "&client_id=" + encode(CLIENT_ID)
            + "&client_secret=" + encode(clientSecret)
            + "&redirect_uri=" + encode(redirectUri)
            + "&grant_type=authorization_code"
            + "&code_verifier=" + encode(verifier);

        HttpRequest tokenRequest = HttpRequest.newBuilder()
                .uri(URI.create(TOKEN_URL))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build();

        HttpResponse<String> tokenResponse = httpClient.send(
                tokenRequest,
                HttpResponse.BodyHandlers.ofString()
        );

        if (tokenResponse.statusCode() != 200) {
            throw new Exception(
                    "Google token exchange failed (HTTP "
                    + tokenResponse.statusCode() + "): "
                    + tokenResponse.body()
            );
        }

        JsonObject tokenJson = JsonParser.parseString(
                tokenResponse.body()
        ).getAsJsonObject();

        if (!tokenJson.has("id_token")) {
            throw new Exception("Google did not return an ID token.");
        }

        String idToken = tokenJson.get("id_token").getAsString();

        return verifyIdToken(idToken, nonce);
    }

    private GoogleIdentity verifyIdToken(
            String idToken,
            String expectedNonce) throws Exception {

        String[] parts = idToken.split("\\.");

        if (parts.length != 3) {
            throw new Exception("Invalid Google ID token format.");
        }

        JsonObject header = decodeJson(parts[0]);
        JsonObject claims = decodeJson(parts[1]);

        if (!header.has("alg")
                || !"RS256".equals(header.get("alg").getAsString())) {
            throw new Exception("Unsupported ID token signature algorithm.");
        }

        if (!header.has("kid")) {
            throw new Exception("Google signing key ID missing.");
        }

        String keyId = header.get("kid").getAsString();

        JsonObject keySet = fetchGoogleKeys();
        JsonArray keys = keySet.getAsJsonArray("keys");

        JsonObject matchingKey = null;

        for (JsonElement element : keys) {
            JsonObject key = element.getAsJsonObject();

            if (key.has("kid")
                    && keyId.equals(key.get("kid").getAsString())) {
                matchingKey = key;
                break;
            }
        }

        if (matchingKey == null) {
            throw new Exception("Google signing key not found.");
        }

        RSAPublicKey publicKey = createPublicKey(matchingKey);

        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initVerify(publicKey);

        signature.update(
                (parts[0] + "." + parts[1])
                        .getBytes(StandardCharsets.US_ASCII)
        );

        byte[] signatureBytes = Base64.getUrlDecoder().decode(parts[2]);

        if (!signature.verify(signatureBytes)) {
            throw new Exception("Google ID token signature is invalid.");
        }

        String issuer = stringClaim(claims, "iss");

        if (!"https://accounts.google.com".equals(issuer)
                && !"accounts.google.com".equals(issuer)) {
            throw new Exception("Invalid Google token issuer.");
        }

        boolean audienceValid = false;

        if (claims.has("aud")) {
            JsonElement audience = claims.get("aud");

            if (audience.isJsonPrimitive()) {
                audienceValid = CLIENT_ID.equals(audience.getAsString());
            } else if (audience.isJsonArray()) {
                for (JsonElement item : audience.getAsJsonArray()) {
                    if (CLIENT_ID.equals(item.getAsString())) {
                        audienceValid = true;
                        break;
                    }
                }
            }
        }

        if (!audienceValid) {
            throw new Exception("Invalid Google token audience.");
        }

        long expiry = claims.get("exp").getAsLong();

        if (expiry <= Instant.now().getEpochSecond()) {
            throw new Exception("Google ID token has expired.");
        }

        long issuedAt = claims.get("iat").getAsLong();

        if (issuedAt > Instant.now().getEpochSecond() + 60) {
            throw new Exception("Google ID token issue time is invalid.");
        }

        if (!expectedNonce.equals(stringClaim(claims, "nonce"))) {
            throw new Exception("Google nonce verification failed.");
        }

        if (!claims.has("email_verified")
                || !claims.get("email_verified").getAsBoolean()) {
            throw new Exception("Google email is not verified.");
        }

        String email = stringClaim(claims, "email");
        String subject = stringClaim(claims, "sub");
        String name = stringClaim(claims, "name");

        if (email == null || subject == null) {
            throw new Exception("Google account information is incomplete.");
        }

        return new GoogleIdentity(subject, email, name);
    }

    private JsonObject fetchGoogleKeys() throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(CERTS_URL))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new Exception("Unable to retrieve Google's public keys.");
        }

        return JsonParser.parseString(response.body()).getAsJsonObject();
    }

    private RSAPublicKey createPublicKey(JsonObject key) throws Exception {

        String modulus = key.get("n").getAsString();
        String exponent = key.get("e").getAsString();

        BigInteger n = new BigInteger(
                1, Base64.getUrlDecoder().decode(modulus)
        );

        BigInteger e = new BigInteger(
                1, Base64.getUrlDecoder().decode(exponent)
        );

        RSAPublicKeySpec spec = new RSAPublicKeySpec(n, e);

        return (RSAPublicKey) KeyFactory.getInstance("RSA")
                .generatePublic(spec);
    }

    private static JsonObject decodeJson(String segment) {
        byte[] decoded = Base64.getUrlDecoder().decode(segment);

        return JsonParser.parseString(
                new String(decoded, StandardCharsets.UTF_8)
        ).getAsJsonObject();
    }

    private static String stringClaim(JsonObject claims, String name) {
        if (!claims.has(name) || claims.get(name).isJsonNull()) {
            return null;
        }

        return claims.get(name).getAsString();
    }

    private static String randomValue(SecureRandom random) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    private static Map<String, String> parseQuery(String query) {

        Map<String, String> result = new HashMap<>();

        if (query == null) {
            return result;
        }

        for (String pair : query.split("&")) {
            String[] parts = pair.split("=", 2);

            String key = URLDecoder.decode(
                    parts[0], StandardCharsets.UTF_8
            );

            String value = parts.length > 1
                    ? URLDecoder.decode(
                            parts[1], StandardCharsets.UTF_8
                    )
                    : "";

            result.put(key, value);
        }

        return result;
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    public static class GoogleIdentity {

        private final String googleId;
        private final String email;
        private final String name;

        public GoogleIdentity(String googleId, String email, String name) {
            this.googleId = googleId;
            this.email = email;
            this.name = name;
        }

        public String getGoogleId() {
            return googleId;
        }

        public String getEmail() {
            return email;
        }

        public String getName() {
            return name;
        }
    }
}
