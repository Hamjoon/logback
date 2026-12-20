package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import org.junit.Test;

import java.io.File;
import java.net.URL;

import static org.junit.Assert.*;

public class IncludeAction_filePathAsURL_6_STest {

    /**
     * A thin wrapper that makes the protected {@code filePathAsURL} method
     * accessible for testing.
     */
    private static class TestableIncludeAction extends IncludeAction {
        URL invokeFilePathAsURL(String path) throws ActionException {
            return super.filePathAsURL(path);
        }
    }

    @Test
    public void testFilePathAsURL() throws Exception {
        TestableIncludeAction action = new TestableIncludeAction();

        // 1. A string that looks like a URL is treated as a file path and therefore
        //    results in a URL with the "file" protocol.
        String urlString = "http://www.example.com/config.xml";
        URL urlResult = action.invokeFilePathAsURL(urlString);
        assertNotNull("URL result must not be null for a non‑empty string", urlResult);
        assertEquals("Protocol must be 'file' because the method treats the string as a file path",
                "file", urlResult.getProtocol());
        // The path component should contain the original string (minus the scheme colon)
        assertTrue("URL path should contain the original string representation",
                urlResult.getPath().contains("http:/www.example.com/config.xml"));

        // 2. A file system path (absolute) should be converted to a file: URL.
        File tempFile = File.createTempFile("include-action-test", ".tmp");
        tempFile.deleteOnExit();
        String filePath = tempFile.getAbsolutePath();
        URL fileUrl = action.invokeFilePathAsURL(filePath);
        assertNotNull("URL result must not be null for a valid file path", fileUrl);
        assertEquals("Protocol must be 'file' for a file system path", "file", fileUrl.getProtocol());
        // The URL's path component should end with the temporary file name.
        assertTrue("URL path should end with the temporary file name",
                fileUrl.getPath().endsWith(tempFile.getName()));

        // 3. An empty (or null) path should result in a null URL.
        assertNull("Empty string should yield null URL", action.invokeFilePathAsURL(""));
        assertNull("Null path should yield null URL", action.invokeFilePathAsURL(null));
    }
}
