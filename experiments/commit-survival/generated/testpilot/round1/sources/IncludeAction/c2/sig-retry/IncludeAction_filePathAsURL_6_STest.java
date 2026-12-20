package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.IncludeAction;
import org.junit.Test;

import java.io.File;
import java.net.URL;

import static org.junit.Assert.*;

public class IncludeAction_filePathAsURL_6_STest {

    @Test
    public void testFilePathAsURL() throws Exception {
        IncludeAction action = new IncludeAction();

        // 1. When the supplied string looks like a URL, IncludeAction.filePathAsURL treats it as a file path.
        String urlString = "http://example.com/test";
        URL urlFromString = action.filePathAsURL(urlString);
        URL expectedUrlFromString = new File(urlString).toURI().toURL();
        assertEquals(
                "IncludeAction.filePathAsURL should treat the input as a file path even if it looks like a URL",
                expectedUrlFromString,
                urlFromString
        );

        // 2. When the supplied string is a file system path it should be converted to a file URL.
        File tempFile = File.createTempFile("includeActionTest", ".txt");
        tempFile.deleteOnExit(); // clean up after the test
        String filePath = tempFile.getAbsolutePath();

        URL urlFromFilePath = action.filePathAsURL(filePath);
        assertEquals(
                "The URL returned for a file path should be a file URL pointing to the same file",
                tempFile.toURI().toURL(),
                urlFromFilePath
        );
    }
}
