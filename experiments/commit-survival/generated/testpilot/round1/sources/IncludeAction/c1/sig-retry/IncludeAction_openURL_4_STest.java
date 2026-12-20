package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.IncludeAction;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class IncludeAction_openURL_4_STest {

    /**
     * Tests {@link IncludeAction#openURL(URL)} via a public wrapper.
     *
     * <p>The test covers two cases in a single method (as required):
     * <ul>
     *   <li>Opening a valid {@code file:} URL that points to an existing temporary file.
     *       The returned {@link InputStream} must be non‑null and must contain the expected data.</li>
     *   <li>Opening an invalid {@code file:} URL that points to a non‑existent file.
     *       The method should handle the {@link IOException} internally and return {@code null}.</li>
     * </ul>
     */
    @Test
    public void testOpenURL() throws Exception {
        // -----------------------------------------------------------------
        // 1. Valid URL – temporary file with known content
        // -----------------------------------------------------------------
        Path tempFile = Files.createTempFile("include-action-test", ".txt");
        try {
            byte[] expected = "logback-test".getBytes("UTF-8");
            Files.write(tempFile, expected);

            URL validUrl = tempFile.toUri().toURL();

            // Local subclass that exposes the protected method as public
            class TestIncludeAction extends IncludeAction {
                public InputStream callOpenURL(URL url) {
                    return super.openURL(url);
                }
            }

            TestIncludeAction testAction = new TestIncludeAction();

            InputStream is = testAction.callOpenURL(validUrl);
            assertNotNull("InputStream should not be null for an existing file", is);
            try {
                byte[] actual = new byte[expected.length];
                int read = is.read(actual);
                assertEquals("Number of bytes read must match", expected.length, read);
                assertArrayEquals("Content read from InputStream must match the file content", expected, actual);
            } finally {
                is.close();
            }

            // -----------------------------------------------------------------
            // 2. Invalid URL – points to a non‑existent file
            // -----------------------------------------------------------------
            File nonExistent = new File(tempFile.getParent().toFile(),
                    "nonexistent-" + System.nanoTime() + ".txt");
            URL invalidUrl = nonExistent.toURI().toURL();

            InputStream nullStream = testAction.callOpenURL(invalidUrl);
            assertNull("openURL should return null when the URL cannot be opened", nullStream);
        } finally {
            // Clean up the temporary file
            Files.deleteIfExists(tempFile);
        }
    }
}
