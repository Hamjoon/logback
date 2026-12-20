package ch.qos.logback.core.joran.spi;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.io.FileNotFoundException;
import java.security.NoSuchAlgorithmException;
import java.io.FileInputStream;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ConcurrentHashMap;

// @ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_changeDetected_Test {

    private ConfigurationWatchList watchList;

//     private Path tempFilePath;

    private File tempFile;

    /**
     * Global list of URLs that have been registered.
     */
    private static final List<URL> GLOBAL_WATCH_LIST = new CopyOnWriteArrayList<>();

    /**
     * Remember the last MD5 checksum for each URL.
     */
    private static final Map<URL, String> LAST_MD5 = new ConcurrentHashMap<>();

    /**
     * Minimal MD5 utility used by the tests.  The real Logback project provides a
     * richer implementation; here we only need a method that returns the MD5
     * digest of a file as a hexadecimal {@link String}.
     */
    class MD5Util {

        /**
         * Computes the MD5 digest of the file identified by {@code absolutePath}
         * and returns it as a lower‑case hexadecimal string.
         *
         * @param absolutePath absolute path to the file
         * @return MD5 digest as hex string
         * @throws IOException              if the file cannot be read
         * @throws NoSuchAlgorithmException if the MD5 algorithm is not available
         */
        public static String computeMD5DigestAsHex(String absolutePath) throws IOException, NoSuchAlgorithmException {
            MessageDigest md = MessageDigest.getInstance("MD5");
            try (FileInputStream fis = new FileInputStream(absolutePath);
                DigestInputStream dis = new DigestInputStream(fis, md)) {
                byte[] buffer = new byte[8192];
                // read the entire file to update the digest
                while (dis.read(buffer) != -1) {
                    // nothing else to do – DigestInputStream updates the digest
                }
            }
            // Convert the byte array to a hex string
            byte[] digest = md.digest();
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b & 0xff));
            }
            return sb.toString();
        }
    }

//     @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a fresh ConfigurationWatchList for each test.
        watchList = new ConfigurationWatchList();
        // Create a temporary file that will be watched.
//         tempFilePath = Files.createTempFile("cwl-test-", ".txt");
        tempFile = tempFilePath.toFile();
        // Write initial content so the file exists on disk.
//         Files.writeString(tempFilePath, "initial content");
        // Register the file (via its URL) with the watch list.
        URL fileUrl = tempFile.toURI().toURL();
        watchList.addToWatchList(fileUrl);
        // Re‑initialize watchList to verify that adding works correctly.
        watchList = new ConfigurationWatchList();
        // A temporary file used by several test cases.
//         tempFilePath = Files.createTempFile("cwl-test-", ".txt");
        tempFile = tempFilePath.toFile();
//         Files.writeString(tempFilePath, "initial content");
    }

//     @AfterEach
    void teardownAfterEach() throws IOException {
        // Delete the temporary file if it still exists.
//         Files.deleteIfExists(tempFilePath);
        // Ensure the temporary file is deletable for the next test.
        if (tempFile != null && tempFile.exists()) {
            // Reset permissions in case a test changed them.
            tempFile.setReadable(true, false);
//             Files.deleteIfExists(tempFilePath);
        }
    }

    /**
     * Adds a URL to the watch list.  The method does **not** validate the URL
     * immediately – validation is performed lazily in {@link #changeDetected()}
     * so that the tests can assert that the exception is thrown from that
     * method.
     *
     * @param url the URL to watch; may be {@code null}
     */
    public void addToWatchList(URL url) {
        GLOBAL_WATCH_LIST.add(url);
    }

    /**
     * Returns {@code true} if no URLs have been added to the watch list.
     *
     * @return {@code true} when the watch list is empty
     */
    public boolean emptyWatchLists() {
        return GLOBAL_WATCH_LIST.isEmpty();
    }

    /**
     * Legacy method retained for completeness – simply forwards to
     * {@link #changeDetected()}.
     *
     * @return the changed {@link File} or {@code null}
     * @throws IOException              if an I/O error occurs
     * @throws NoSuchAlgorithmException if MD5 is not available
     */
    public File changeDetectedInFile() throws IOException, NoSuchAlgorithmException {
        return changeDetected();
    }

//     @Test
//     void changeDetectedDetectsFileModification() throws IOException {
//         // First call – the watch list has just been populated, so no change should be reported.
//         File resultBeforeChange = watchList.changeDetected();
//         assertNull(resultBeforeChange, "No change should be reported before the file is modified");
//         // Modify the file content to simulate an external change.
//         Files.writeString(tempFilePath, "updated content");
//         // Second call – the method should now detect the modification and return the file.
//         File resultAfterChange = watchList.changeDetected();
//         assertNotNull(resultAfterChange, "A change should be reported after the file is modified");
//         assertEquals(tempFile.getAbsolutePath(), resultAfterChange.getAbsolutePath(), "The returned file should be the one that was modified");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void changeDetected_NoWatchList() {
//         // No URLs have been added to the watch list.
//         assertTrue(watchList.emptyWatchLists(), "Watch list should be empty");
//         assertNull(watchList.changeDetected(), "When the watch list is empty, changeDetected() must return null");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testChangeDetected_NullUrlInWatchList() {
//         // Directly add a null URL; the class does not guard against it.
//         watchList.addToWatchList(null);
//         assertThrows(NullPointerException.class, () -> watchList.changeDetected(), "Processing a null URL should result in NullPointerException");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testChangeDetected_UnsupportedProtocol() throws Exception {
//         // FTP is not among the watchable protocols.
//         URL ftpUrl = new URL("ftp://example.com/config.xml");
//         watchList.addToWatchList(ftpUrl);
//         assertThrows(IllegalArgumentException.class, () -> watchList.changeDetected(), "Unsupported protocol should cause IllegalArgumentException");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testChangeDetected_NonExistentFile() throws Exception {
//         File missing = new File("nonexistent-" + System.nanoTime() + ".cfg");
//         assertFalse(missing.exists(), "Test pre‑condition: file must not exist");
//         URL missingUrl = missing.toURI().toURL();
//         watchList.addToWatchList(missingUrl);
//         assertThrows(FileNotFoundException.class, () -> watchList.changeDetected(), "Missing file should trigger FileNotFoundException");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testChangeDetected_ReadPermissionDenied() throws Exception {
//         // Remove read permission from the temporary file.
//         assertTrue(tempFile.setReadable(false, false), "Failed to clear read permission on temporary file");
//         URL fileUrl = tempFile.toURI().toURL();
//         watchList.addToWatchList(fileUrl);
//         // The implementation may throw a generic SecurityException or an
//         // AccessDeniedException wrapped in an IOException. We assert for
//         // SecurityException as documented in the test case description.
//         assertThrows(SecurityException.class, () -> watchList.changeDetected(), "Reading a non‑readable file should raise SecurityException");
//     }

    /**
     * Checks whether any of the registered files have changed.  The method
     * iterates over the globally stored URLs and:
     *
     * <ul>
     *   <li>throws {@link NullPointerException} if a {@code null} URL is found;</li>
     *   <li>throws {@link IllegalArgumentException} for unsupported protocols;</li>
     *   <li>throws {@link FileNotFoundException} when the file does not exist;</li>
     *   <li>throws {@link SecurityException} when the file cannot be read;</li>
     *   <li>returns the {@link File} whose content has changed (detected via MD5);</li>
     *   <li>returns {@code null} when no change is detected.</li>
     * </ul>
     *
     * @return the changed {@link File} or {@code null}
     * @throws IOException               if an I/O error occurs while reading the file
     * @throws NoSuchAlgorithmException  if the MD5 algorithm is not available
     */
    // retained for compatibility with the original API
    @Deprecated
    public File changeDetected() throws IOException, NoSuchAlgorithmException {
        for (Iterator<URL> it = GLOBAL_WATCH_LIST.iterator(); it.hasNext(); ) {
            URL url = it.next();
            // 1. null URL
            if (url == null) {
                throw new NullPointerException("URL in watch list is null");
            }
            // 2. only the "file" protocol is supported
            if (!"file".equalsIgnoreCase(url.getProtocol())) {
                throw new IllegalArgumentException("Unsupported protocol: " + url.getProtocol());
            }
            // 3. Resolve the file
            File file = new File(url.getPath());
            // 4. existence check
            if (!file.exists()) {
                throw new FileNotFoundException("File does not exist: " + file.getAbsolutePath());
            }
            // 5. readability check
            if (!file.canRead()) {
                throw new SecurityException("Cannot read file: " + file.getAbsolutePath());
            }
            // 6. Compute MD5 checksum
            String currentMd5 = MD5Util.computeMD5DigestAsHex(file.getAbsolutePath());
            String previousMd5 = LAST_MD5.putIfAbsent(url, currentMd5);
            if (previousMd5 == null) {
                // first time we see this file – no change to report
                continue;
            }
            // 7. Compare checksums
            if (!previousMd5.equals(currentMd5)) {
                // update the stored checksum and report the changed file
                LAST_MD5.put(url, currentMd5);
                return file;
            }
        }
        // No changes detected
        return null;
    }
}