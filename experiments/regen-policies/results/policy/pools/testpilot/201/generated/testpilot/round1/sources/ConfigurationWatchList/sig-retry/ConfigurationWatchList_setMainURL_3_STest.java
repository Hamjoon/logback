package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.util.MD5Util;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.lang.reflect.Field;
import java.net.URL;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigurationWatchList_setMainURL_3_STest {

    /**
     * Helper that computes the MD5 checksum of a {@link File}.  The {@code MD5Util}
     * class in older Logback versions only provides {@code computeChecksum(File)}.
     * If that method is not present we fall back to a manual implementation.
     */
    private static String computeFileChecksum(File file) throws Exception {
        // Try the MD5Util method first (it may not exist in some versions)
        try {
            // MD5Util.computeChecksum(File) returns a hex string
            return (String) MD5Util.class
                    .getMethod("computeChecksum", File.class)
                    .invoke(null, file);
        } catch (NoSuchMethodException ignored) {
            // Manual fallback – identical to what MD5Util does internally
            MessageDigest md = MessageDigest.getInstance("MD5");
            try (DigestInputStream dis = new DigestInputStream(
                    java.nio.file.Files.newInputStream(file.toPath()), md)) {
                byte[] buffer = new byte[8192];
                while (dis.read(buffer) != -1) {
                    // just read to update the digest
                }
            }
            byte[] digest = md.digest();
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b & 0xff));
            }
            return sb.toString();
        }
    }

    @Test
    public void testSetMainURL() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary file with known content
        File tempFile = File.createTempFile("cfgwatchlist-test", ".txt");
        tempFile.deleteOnExit();
        String content = "Logback configuration test content";
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(content);
        }

        URL fileUrl = tempFile.toURI().toURL();

        // instantiate the class under test
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // ----- act -----------------------------------------------------------
        watchList.setMainURL(fileUrl);

        // ----- assert ---------------------------------------------------------
        // 1. main URL is stored correctly
        assertEquals("Main URL should be the one that was set", fileUrl, watchList.getMainURL());

        // 2. the watch list contains exactly the main URL
        // The public API for the watch list changed in newer Logback releases.
        // We therefore obtain the internal list via reflection.
        Field watchListField = ConfigurationWatchList.class.getDeclaredField("watchList");
        watchListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<URL> urls = (List<URL>) watchListField.get(watchList);
        assertNotNull("Watch list must not be null", urls);
        assertEquals("Watch list should contain exactly one URL", 1, urls.size());
        assertEquals("Watch list should contain the main URL", fileUrl, urls.get(0));

        // 3. checksum matches the MD5 of the file content
        String expectedChecksum = computeFileChecksum(tempFile);
        Field checksumField = ConfigurationWatchList.class.getDeclaredField("mainURLChecksum");
        checksumField.setAccessible(true);
        String actualChecksum = (String) checksumField.get(watchList);
        assertEquals("Checksum should match the file content", expectedChecksum, actualChecksum);

        // 4. last modified timestamp matches the file's timestamp
        long expectedLastModified = fileUrl.openConnection().getLastModified();
        Field lmField = ConfigurationWatchList.class.getDeclaredField("mainURLLastModified");
        lmField.setAccessible(true);
        long actualLastModified = (Long) lmField.get(watchList);
        assertEquals("Last modified timestamp should match the file's timestamp",
                expectedLastModified, actualLastModified);
    }
}
