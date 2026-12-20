package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.net.URL;
import java.net.URISyntaxException;

public class ConfigurationWatchList_convertToFile_8_STest {

    @Test
    public void testConvertToFile() throws Exception {
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // 1. null URL should return null
        assertNull("convertToFile(null) must return null", watchList.convertToFile(null));

        // 2. Normal, well‑formed file URL – should be converted via URI
        File normalFile = File.createTempFile("cwl_test_normal", ".txt");
        normalFile.deleteOnExit();
        URL normalUrl = normalFile.toURI().toURL();

        File normalResult = watchList.convertToFile(normalUrl);
        assertNotNull("Result should not be null for a valid URL", normalResult);
        assertEquals("File path should match the original file", normalFile.getAbsolutePath(),
                normalResult.getAbsolutePath());

        // 3. URL containing an illegal character (space) – toURI() throws URISyntaxException,
        //    fallback should use url.getFile()
        String tmpDir = System.getProperty("java.io.tmpdir");
        File spaceFile = new File(tmpDir, "space file.txt");
        spaceFile.createNewFile();
        spaceFile.deleteOnExit();

        // Construct a URL with an unescaped space – this will cause toURI() to fail
        URL spaceUrl = new URL("file:" + spaceFile.getAbsolutePath());

        // Verify that toURI indeed throws (sanity check)
        try {
            spaceUrl.toURI();
            fail("Expected URISyntaxException when converting URL with space to URI");
        } catch (URISyntaxException ignored) {
            // expected
        }

        File spaceResult = watchList.convertToFile(spaceUrl);
        assertNotNull("Result should not be null for URL with space", spaceResult);
        assertEquals("Fallback conversion should yield the same path as the original file",
                spaceFile.getAbsolutePath(), spaceResult.getAbsolutePath());
    }
}
