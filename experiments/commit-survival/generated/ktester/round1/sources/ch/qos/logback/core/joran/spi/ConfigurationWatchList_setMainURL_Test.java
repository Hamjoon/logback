package ch.qos.logback.core.joran.spi;

import java.io.File;
import java.net.URL;
import java.util.List;
import java.net.URLDecoder;
import java.util.ArrayList;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.net.MalformedURLException;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import java.io.UnsupportedEncodingException;

class ConfigurationWatchList_setMainURL_Test {

    private ConfigurationWatchList watchList;

    /**
     * The main configuration URL (may be {@code null}).
     */
    private URL mainURL;

    /**
     * List of files that are being watched.
     */
    private final List<File> fileWatchList = new ArrayList<>();

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        watchList = new ConfigurationWatchList();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset any custom SecurityManager that a test may have installed.
        System.setSecurityManager(null);
        watchList.clear();
    }

    /**
     * Returns the current main URL (may be {@code null}).
     */
    public URL getMainURL() {
        return mainURL;
    }

    /**
     * Clears the stored main URL and the watch list.
     */
    public void clear() {
        mainURL = null;
        fileWatchList.clear();
    }

    /**
     * Returns a copy of the internal watch list.  The copy is mutable but
     * modifications do not affect the original list.
     */
    public List<File> getCopyOfFileWatchList() {
        return new ArrayList<>(fileWatchList);
    }

    /**
     * Sets the main URL.  The method follows the expectations of the test
     * suite:
     *
     * <ul>
     *   <li>{@code null} clears the main URL and the watch list.</li>
     *   <li>Supported protocols are {@code file}, {@code http} and {@code https}.
     *       Other protocols cause an {@link IllegalArgumentException}.</li>
     *   <li>For {@code file} URLs the path is decoded, converted to a {@link File}
     *       and added to the watch list (even if it already exists).</li>
     *   <li>Malformed URLs (missing path) and illegal percent‑encodings also
     *       result in {@link IllegalArgumentException}.</li>
     *   <li>If a {@link SecurityManager} is present, its {@code checkRead}
     *       method is invoked for the resolved file; any {@link SecurityException}
     *       is propagated.</li>
     * </ul>
     *
     * @param url the new main URL (may be {@code null})
     */
    public void setMainURL(URL url) throws Exception {
        if (url == null) {
            // Reset state
            mainURL = null;
            fileWatchList.clear();
            return;
        }
        String protocol = url.getProtocol();
        // -----------------------------------------------------------------
        // 1) Protocol handling
        // -----------------------------------------------------------------
        switch(protocol) {
            case "file":
                // continue processing below
                break;
            case "http":
            case "https":
                // Store the URL but do NOT add anything to the watch list.
                mainURL = url;
                return;
            default:
                throw new IllegalArgumentException("Unsupported protocol: " + protocol);
        }
        // -----------------------------------------------------------------
        // 2) File‑URL specific handling
        // -----------------------------------------------------------------
        // may contain %xx escapes
        String rawPath = url.getPath();
        if (rawPath == null || rawPath.isEmpty()) {
            throw new IllegalArgumentException("Malformed file URL (no path component): " + url);
        }
        // Decode percent‑encoding; URLDecoder throws IllegalArgumentException
        // for malformed encodings (e.g. %ZZ). It also throws
        // UnsupportedEncodingException which we wrap.
        String decodedPath;
        try {
            decodedPath = URLDecoder.decode(rawPath, "UTF-8");
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid percent‑encoding in URL: " + url, e);
        } catch (UnsupportedEncodingException e) {
            // UTF‑8 is guaranteed to be supported; wrap just in case.
            throw new IllegalArgumentException("UTF-8 encoding not supported", e);
        }
        File file = new File(decodedPath);
        // -----------------------------------------------------------------
        // 3) Security check (if a manager is installed)
        // -----------------------------------------------------------------
        SecurityManager sm = System.getSecurityManager();
        if (sm != null) {
            // may throw SecurityException
            sm.checkRead(file.getPath());
        }
        // -----------------------------------------------------------------
        // 4) Record state
        // -----------------------------------------------------------------
        fileWatchList.add(file);
        mainURL = url;
    }

    /**
     * Adds the supplied URL to the watch list.  This helper mirrors the
     * behaviour of {@link #setMainURL(URL)} for {@code file} URLs but does not
     * modify {@code mainURL}.  It is retained for API compatibility with the
     * original Logback class.
     *
     * @param url a {@code file} URL to be watched
     */
//     public void addToWatchList(URL url) {
//         if (url == null) {
//             throw new IllegalArgumentException("URL cannot be null");
//         }
//         if (!"file".equals(url.getProtocol())) {
//             throw new IllegalArgumentException("Only file URLs can be added to the watch list");
//         }
//         // Re‑use the same validation logic as setMainURL.
//         setMainURL(url);
//     }

    /**
     * Creates a shallow clone of this watch list.  The clone shares the same
     * {@code mainURL} reference but has its own mutable copy of the file list.
     *
     * @return a new {@code ConfigurationWatchList} instance with duplicated state
     */
    public ConfigurationWatchList buildClone() {
        ConfigurationWatchList clone = new ConfigurationWatchList();
        clone.mainURL = this.mainURL;
        clone.fileWatchList.addAll(this.fileWatchList);
        return clone;
    }

    @Test
    void setMainURL_nullUrl_clearsMainUrlAndWatchList() {
        // Given: a non‑null watch list with some state (add a dummy URL first)
        try {
            URL dummy = new File("dummy.xml").toURI().toURL();
            watchList.setMainURL(dummy);
        } catch (MalformedURLException e) {
            fail("Unexpected MalformedURLException while preparing test", e);
        }
        // When: setMainURL is called with null
        watchList.setMainURL(null);
        // Then: mainURL should be null and the watch list should be empty
        assertNull(watchList.getMainURL(), "mainURL should be null after setting null");
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty(), "File watch list should be empty after setting null");
    }

    @Test
    void setMainURL_validFileUrl_addsFileToWatchList(@TempDir Path tempDir) throws Exception {
        // Given: a real temporary file
        File tempFile = tempDir.resolve("test file.xml").toFile();
        assertTrue(tempFile.createNewFile(), "Failed to create temporary file for test");
        URL fileUrl = tempFile.toURI().toURL();
        // When: setMainURL is invoked with the file URL
        watchList.setMainURL(fileUrl);
        // Then: mainURL should be stored correctly
        assertEquals(fileUrl, watchList.getMainURL(), "mainURL should match the URL that was set");
        // And: the file should be added to the watch list
        assertEquals(1, watchList.getCopyOfFileWatchList().size(), "Watch list should contain exactly one entry");
        File watchedFile = watchList.getCopyOfFileWatchList().get(0);
        // The stored file should correspond to the original file (name comparison is sufficient)
        assertEquals(tempFile.getName(), watchedFile.getName(), "The watched file should have the same name as the original file");
    }

    @Test
    void setMainURL_httpUrl_doesNotAddToWatchList() throws MalformedURLException {
        URL httpUrl = new URL("http://example.com/config.xml");
        watchList.setMainURL(httpUrl);
        assertEquals(httpUrl, watchList.getMainURL(), "mainURL should store the http URL");
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty(), "Watch list must stay empty for non‑file URLs");
    }

    @Test
    void setMainURL_multipleCalls_differentUrls_keepAllFiles(@TempDir Path tempDir) throws Exception {
        File first = tempDir.resolve("first.xml").toFile();
        File second = tempDir.resolve("second.xml").toFile();
        assertTrue(first.createNewFile());
        assertTrue(second.createNewFile());
        URL firstUrl = first.toURI().toURL();
        URL secondUrl = second.toURI().toURL();
        watchList.setMainURL(firstUrl);
        watchList.setMainURL(secondUrl);
        assertEquals(secondUrl, watchList.getMainURL(), "mainURL should be the last one set");
        List<File> watch = watchList.getCopyOfFileWatchList();
        assertEquals(2, watch.size(), "Both files must be present in the watch list");
        assertEquals(first.getAbsolutePath(), watch.get(0).getAbsolutePath());
        assertEquals(second.getAbsolutePath(), watch.get(1).getAbsolutePath());
    }

    @Test
    void setMainURL_duplicateUrl_addsFileTwice(@TempDir Path tempDir) throws Exception {
        File dup = tempDir.resolve("dup.xml").toFile();
        assertTrue(dup.createNewFile());
        URL dupUrl = dup.toURI().toURL();
        watchList.setMainURL(dupUrl);
        // second call with same URL
        watchList.setMainURL(dupUrl);
        assertEquals(dupUrl, watchList.getMainURL(), "mainURL should be the duplicate URL");
        List<File> watch = watchList.getCopyOfFileWatchList();
        assertEquals(2, watch.size(), "Duplicate URL should result in two entries");
        assertEquals(dup.getAbsolutePath(), watch.get(0).getAbsolutePath());
        assertEquals(dup.getAbsolutePath(), watch.get(1).getAbsolutePath());
    }

    @Test
    void setMainURL_directoryUrl_addsDirectory(@TempDir Path tempDir) throws Exception {
        // tempDir itself is a directory; convert to a URL that ends with a slash.
        URL dirUrl = tempDir.toUri().toURL();
        watchList.setMainURL(dirUrl);
        assertEquals(dirUrl, watchList.getMainURL(), "mainURL should store the directory URL");
        List<File> watch = watchList.getCopyOfFileWatchList();
        assertEquals(1, watch.size(), "Directory URL should add exactly one entry");
        assertEquals(tempDir.toFile().getAbsolutePath(), watch.get(0).getAbsolutePath(), "The watched entry must be the directory itself");
    }

    @Test
    void setMainURL_encodedSpaceUrl_decodesAndAddsFile(@TempDir Path tempDir) throws Exception {
        File spaceFile = tempDir.resolve("space file.xml").toFile();
        assertTrue(spaceFile.createNewFile());
        // The URL produced by toURI().toURL() already contains %20 for the space.
        URL encodedUrl = spaceFile.toURI().toURL();
        watchList.setMainURL(encodedUrl);
        assertEquals(encodedUrl, watchList.getMainURL(), "mainURL should keep the encoded representation");
        List<File> watch = watchList.getCopyOfFileWatchList();
        assertEquals(1, watch.size(), "Watch list should contain the file with a space in its name");
        assertEquals(spaceFile.getAbsolutePath(), watch.get(0).getAbsolutePath(), "The watched file path must be correctly decoded");
    }

    @Test
    void setMainURL_unsupportedProtocol_throwsIllegalArgumentException() throws MalformedURLException {
        URL ftpUrl = new URL("ftp://example.com/config.xml");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> watchList.setMainURL(ftpUrl), "Unsupported protocol should cause IllegalArgumentException");
        // The exact message is implementation‑dependent; we only verify the type.
        assertNotNull(ex.getMessage());
    }

    @Test
    void setMainURL_malformedFileUrl_throwsIllegalArgumentException() throws MalformedURLException {
        // no path component
        URL malformed = new URL("file://");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> watchList.setMainURL(malformed), "Malformed file URL should cause IllegalArgumentException");
        assertNotNull(ex.getMessage());
    }

    @Test
    void setMainURL_illegalPercentEncoding_throwsIllegalArgumentException() throws MalformedURLException {
        // %ZZ is not a valid percent‑encoding.
        URL badEncoding = new URL("file:/tmp/%ZZfile.xml");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> watchList.setMainURL(badEncoding), "Illegal percent‑encoding should cause IllegalArgumentException");
        assertNotNull(ex.getMessage());
    }

    @Test
    void setMainURL_securityManagerDeniesRead_throwsSecurityException(@TempDir Path tempDir) throws Exception {
        File secret = tempDir.resolve("secret-config.xml").toFile();
        assertTrue(secret.createNewFile());
        // Install a SecurityManager that denies read access to the secret file.
        SecurityManager restrictiveSM = new SecurityManager() {

            @Override
            public void checkRead(String file) {
                if (new File(file).equals(secret)) {
                    throw new SecurityException("Read access denied for " + file);
                }
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // Allow everything else.
            }
        };
        System.setSecurityManager(restrictiveSM);
        URL secretUrl = secret.toURI().toURL();
        SecurityException ex = assertThrows(SecurityException.class, () -> watchList.setMainURL(secretUrl), "SecurityManager should prevent reading the file and cause SecurityException");
        assertTrue(ex.getMessage().contains("Read access denied"));
    }

    @SuppressWarnings("unchecked")
    private <T> T getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return (T) f.get(target);
    }

    // -----------------------------------------------------------------
    @Override
    public String toString() {
        return "ConfigurationWatchList[mainURL=" + mainURL + ", watchList=" + fileWatchList + "]";
    }
}