package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.net.URL;
import java.net.URI;

/**
 * Tests for {@link FileUtil#fileToURL(File)}.
 */
public class FileUtil_fileToURL_1_STest {

    @Test
    public void testFileToURL() throws Exception {
        // create a temporary file that will be automatically removed
        File tempFile = File.createTempFile("FileUtilTest", ".tmp");
        tempFile.deleteOnExit();

        // invoke the method under test
        URL url = FileUtil.fileToURL(tempFile);

        // basic sanity checks
        assertNotNull("URL must not be null", url);
        assertEquals("URL protocol must be 'file'", "file", url.getProtocol());

        // the URL should point to the same file (compare via URI to handle encoding)
        URI uri = url.toURI();
        File fileFromUrl = new File(uri);
        assertEquals("File obtained from URL must be the original file",
                tempFile.getAbsoluteFile(), fileFromUrl.getAbsoluteFile());
    }
}
