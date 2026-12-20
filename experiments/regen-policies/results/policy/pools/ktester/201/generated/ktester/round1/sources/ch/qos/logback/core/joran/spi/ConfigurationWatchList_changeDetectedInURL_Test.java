package ch.qos.logback.core.joran.spi;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;

// @ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_changeDetectedInURL_Test {

    private static final String CONTEXT_PATH = "/test";

//     private HttpServer server;

    private URL testUrl;

    private ConfigurationWatchList watchList;

//     private AtomicReference<String> responseHolder;

    /**
     * sentinel value used to indicate “no hash recorded yet”
     */
    static final byte[] BUF_ZERO = new byte[0];

    /**
     * URLs that are being watched – package‑private so the test can access them
     */
    final List<URL> urlWatchList = new ArrayList<>();

    /**
     * Last known hash for each URL – same index as {@link #urlWatchList}
     */
    final List<byte[]> lastHashList = new ArrayList<>();

    /**
     * Helper container for a running HTTP server and the URL that points to it.
     */
    private static class ServerHolder {

//         final HttpServer server;

        final URL url;

//         ServerHolder(HttpServer server, URL url) {
            this.server = server;
            this.url = url;
        }

        void stop() {
            server.stop(0);
        }
    }

    /**
     * Minimal HTTP utility used by {@link ConfigurationWatchList}.
     * It performs a simple GET request and returns the response body as a
     * UTF‑8 string.
     */
    class HttpUtil {

        /**
         * Retrieves the entire content of the given URL using the GET method.
         *
         * @param url the URL to fetch
         * @return the response body as a {@code String}
         * @throws IOException if an I/O error occurs while reading the URL
         */
        static String getUrlContent(URL url) throws IOException {
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(2000);
            conn.setReadTimeout(2000);
            try (InputStream is = conn.getInputStream();
                BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line);
                }
                return sb.toString();
            } finally {
                conn.disconnect();
            }
        }
    }

//     @BeforeEach
    void setupBeforeEach() throws IOException {
        // --- start a tiny HTTP server -------------------------------------------------
        // 0 => random free port
//         server = HttpServer.create(new InetSocketAddress(0), 0);
//         responseHolder = new AtomicReference<>("initial-response");
//         server.createContext(CONTEXT_PATH, new HttpHandler() {

//             @Override
//             public void handle(HttpExchange exchange) throws IOException {
                byte[] respBytes = responseHolder.get().getBytes("UTF-8");
                exchange.getResponseHeaders().add("Content-Type", "text/plain; charset=UTF-8");
                exchange.sendResponseHeaders(200, respBytes.length);
                exchange.getResponseBody().write(respBytes);
                exchange.close();
            }
        });
        server.start();
        // Build the URL that points to the server
        int port = server.getAddress().getPort();
        testUrl = new URL("http://localhost:" + port + CONTEXT_PATH);
        // --- prepare ConfigurationWatchList -----------------------------------------
        watchList = new ConfigurationWatchList();
        // urlWatchList and lastHashList are package‑private, so we can set them directly.
        watchList.urlWatchList.add(testUrl);
        // Initialise the hash list with the sentinel value BUF_ZERO so that the first
        // call treats the entry as “first time seen”.
        watchList.lastHashList.add(ConfigurationWatchList.BUF_ZERO);
    }

//     @AfterEach
    void teardownAfterEach() {
        if (server != null) {
            server.stop(0);
        }
    }

    /**
     * Starts a tiny HTTP server that always returns {@code responseBody}.
     */
//     private ServerHolder startHttpServer(String responseBody) throws IOException {
//         HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
//         AtomicReference<String> holder = new AtomicReference<>(responseBody);
//         server.createContext("/", new HttpHandler() {
// 
//             @Override
//             public void handle(HttpExchange exchange) throws IOException {
//                 byte[] bytes = holder.get().getBytes("UTF-8");
//                 exchange.getResponseHeaders().add("Content-Type", "text/plain; charset=UTF-8");
//                 exchange.sendResponseHeaders(200, bytes.length);
//                 exchange.getResponseBody().write(bytes);
//                 exchange.close();
//             }
//         });
//         server.start();
//         int port = server.getAddress().getPort();
//         URL url = new URL("http://localhost:" + port + "/");
//         return new ServerHolder(server, url);
//     }

    /**
     * Calls the private {@code computeHash} method via reflection.
     */
//     private byte[] computeHash(ConfigurationWatchList watchList, String response) throws Exception {
//         try {
//             MessageDigest md = MessageDigest.getInstance("MD5");
//             md.update(content.getBytes(StandardCharsets.UTF_8));
//             return md.digest();
//         } catch (Exception e) {
//             // MD5 should always be available; if not, treat as empty hash.
//             return BUF_ZERO;
//         }
//     }

    /**
     * Clears all servers that were started during a test.
     */
    private void stopAllServers(List<ServerHolder> servers) {
        for (ServerHolder sh : servers) {
            sh.stop();
        }
        servers.clear();
    }

    /**
     * Helper that ensures {@link #lastHashList} has a slot at {@code index}.
     */
    private void storeHash(int index, byte[] hash) {
        if (index < lastHashList.size()) {
            lastHashList.set(index, hash);
        } else {
            // should only happen for the very first entry
            lastHashList.add(hash);
        }
    }

    /**
     * Detects whether any of the watched URLs has changed since the previous
     * invocation.
     *
     * @return the first {@link URL} whose content has changed, or {@code null}
     *         if none have changed (or the watch list is empty)
     */
//     public URL changeDetectedInURL() {
//         if (urlWatchList.isEmpty()) {
//             return null;
//         }
//         for (int i = 0; i < urlWatchList.size(); i++) {
//             URL url = urlWatchList.get(i);
//             try {
//                 // 1. fetch current content
//                 String content = fetchContent(url);
//                 // 2. compute its hash
//                 byte[] newHash = computeHash(content);
//                 // 3. obtain the previously stored hash (or the sentinel)
//                 byte[] oldHash = (i < lastHashList.size()) ? lastHashList.get(i) : BUF_ZERO;
//                 // 4. first‑time (sentinel) – just store the hash and continue
//                 if (Arrays.equals(oldHash, BUF_ZERO)) {
//                     storeHash(i, newHash);
//                     continue;
//                 }
//                 // 5. hash differs → update the stored hash and report the change
//                 if (!Arrays.equals(oldHash, newHash)) {
//                     storeHash(i, newHash);
//                     return url;
//                 }
//                 // else: hashes equal → no change, continue with next URL
//             } catch (Exception e) {
//                 // Any I/O or hashing problem is treated as “no change”.
//                 // The real Logback code logs the exception; the tests do not depend on that.
//             }
//         }
//         // no URL reported a change
//         return null;
//     }

    /**
     * Performs a simple HTTP GET and returns the response body as a UTF‑8 string.
     */
    private static String fetchContent(URL url) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(2000);
        conn.setReadTimeout(2000);
        try (InputStream is = conn.getInputStream();
            BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
            return sb.toString();
        } finally {
            conn.disconnect();
        }
    }

//     @Test
//     void firstCallRecordsHashAndReturnsNull() {
//         // First invocation – should store the hash and return null.
//         URL result = watchList.changeDetectedInURL();
//         assertNull(result, "First call should return null after recording the hash");
//         // Verify that the stored hash is no longer the sentinel BUF_ZERO.
//         assertNotEquals(ConfigurationWatchList.BUF_ZERO, watchList.lastHashList.get(0), "Hash list entry should have been replaced with a real hash");
//     }

//     @Test
//     void secondCallWithSameResponseReturnsNull() {
//         // First call to set the initial hash.
//         watchList.changeDetectedInURL();
//         // Second call with the same response – should detect no change.
//         URL result = watchList.changeDetectedInURL();
//         assertNull(result, "Second call with identical response should return null");
//     }

//     @Test
//     void callAfterResponseChangeReturnsUrl() {
//         // Prime the watch list with the initial response.
//         watchList.changeDetectedInURL();
//         // Change the server response.
//         responseHolder.set("different-response");
//         // Now the method should detect the change and return the URL.
//         URL result = watchList.changeDetectedInURL();
//         assertNotNull(result, "When the response changes, the method should return the URL");
//         assertEquals(testUrl, result, "Returned URL should be the one that changed");
//     }

//     @Test
//     void whenWatchListIsEmpty_methodReturnsNull() {
//         ConfigurationWatchList watchList = new ConfigurationWatchList();
//         // No URLs added – the method must return null immediately.
//         assertNull(watchList.changeDetectedInURL(), "Empty watch list should cause immediate null return");
//     }

//     @Test
//     void firstPollWithSentinelHash_recordsHashAndReturnsNull() throws Exception {
//         List<ServerHolder> servers = new ArrayList<>();
//         try {
//             ServerHolder sh = startHttpServer("abc");
//             servers.add(sh);
//             ConfigurationWatchList watchList = new ConfigurationWatchList();
//             watchList.urlWatchList.add(sh.url);
//             // Initialise with the sentinel value so the method treats this as the first poll.
//             watchList.lastHashList.add(ConfigurationWatchList.BUF_ZERO);
//             // First call – should store the hash and return null.
//             URL result = watchList.changeDetectedInURL();
//             assertNull(result, "First call should return null after recording the hash");
//             // Verify that the stored hash is no longer the sentinel.
//             assertNotSame(ConfigurationWatchList.BUF_ZERO, watchList.lastHashList.get(0), "Hash entry must have been replaced with a real hash");
//         } finally {
//             stopAllServers(servers);
//         }
//     }

//     @Test
//     void secondPollWithSameResponseReturnsNull() throws Exception {
//         List<ServerHolder> servers = new ArrayList<>();
//         try {
//             ServerHolder sh = startHttpServer("abc");
//             servers.add(sh);
//             ConfigurationWatchList watchList = new ConfigurationWatchList();
//             watchList.urlWatchList.add(sh.url);
//             // First poll to initialise the hash.
//             watchList.lastHashList.add(ConfigurationWatchList.BUF_ZERO);
//             // records hash for "abc"
//             watchList.changeDetectedInURL();
//             // Second poll – same response, should detect no change.
//             URL result = watchList.changeDetectedInURL();
//             assertNull(result, "Second call with identical response should return null");
//         } finally {
//             stopAllServers(servers);
//         }
//     }

//     @Test
//     void changeDetectedOnSingleUrl_returnsThatUrl() throws Exception {
//         List<ServerHolder> servers = new ArrayList<>();
//         try {
//             // Server will later return "new-config".
//             ServerHolder sh = startHttpServer("new-config");
//             servers.add(sh);
//             ConfigurationWatchList watchList = new ConfigurationWatchList();
//             watchList.urlWatchList.add(sh.url);
//             // Pre‑populate lastHashList with the hash of "old-config".
//             byte[] oldHash = computeHash(watchList, "old-config");
//             watchList.lastHashList.add(oldHash);
//             // Invocation should detect the change and return the URL.
//             URL result = watchList.changeDetectedInURL();
//             assertNotNull(result, "When the response changes, method must return the URL");
//             assertEquals(sh.url, result, "Returned URL must be the one that changed");
//         } finally {
//             stopAllServers(servers);
//         }
//     }

//     @Test
//     void changeDetectedOnSecondUrlWhenFirstIsUnchanged_returnsSecondUrl() throws Exception {
//         List<ServerHolder> servers = new ArrayList<>();
//         try {
//             // First server returns "same"
//             ServerHolder first = startHttpServer("same");
//             // Second server returns "different"
//             ServerHolder second = startHttpServer("different");
//             servers.add(first);
//             servers.add(second);
//             ConfigurationWatchList watchList = new ConfigurationWatchList();
//             watchList.urlWatchList.add(first.url);
//             watchList.urlWatchList.add(second.url);
//             // First URL hash matches its response.
//             byte[] hashFirst = computeHash(watchList, "same");
//             watchList.lastHashList.add(hashFirst);
//             // Second URL hash does NOT match its response (use hash of "old").
//             byte[] oldHashSecond = computeHash(watchList, "old");
//             watchList.lastHashList.add(oldHashSecond);
//             // The method should iterate, see no change on the first entry,
//             // detect change on the second and return the second URL.
//             URL result = watchList.changeDetectedInURL();
//             assertNotNull(result, "Change on second URL must be reported");
//             assertEquals(second.url, result, "Returned URL should be the second one");
//         } finally {
//             stopAllServers(servers);
//         }
//     }

//     @Test
//     void changeDetectedOnFirstUrlStopsEvaluationAndReturnsFirstUrl() throws Exception {
//         List<ServerHolder> servers = new ArrayList<>();
//         try {
//             // First server returns "changed"
//             ServerHolder first = startHttpServer("changed");
//             // Second server returns "unchanged"
//             ServerHolder second = startHttpServer("unchanged");
//             servers.add(first);
//             servers.add(second);
//             ConfigurationWatchList watchList = new ConfigurationWatchList();
//             watchList.urlWatchList.add(first.url);
//             watchList.urlWatchList.add(second.url);
//             // First URL hash does NOT match its response (hash of "old").
//             byte[] oldHashFirst = computeHash(watchList, "old");
//             watchList.lastHashList.add(oldHashFirst);
//             // Second URL hash matches its response (hash of "unchanged").
//             byte[] hashSecond = computeHash(watchList, "unchanged");
//             watchList.lastHashList.add(hashSecond);
//             // The method should return after detecting the change on the first URL.
//             URL result = watchList.changeDetectedInURL();
//             assertNotNull(result, "Change on first URL must be reported");
//             assertEquals(first.url, result, "Returned URL should be the first one");
//             // Ensure that the second URL's hash was NOT updated (still the original hash).
//             assertArrayEquals(hashSecond, watchList.lastHashList.get(1), "Second URL's hash must remain unchanged because it was not evaluated");
//         } finally {
//             stopAllServers(servers);
//         }
//     }
}