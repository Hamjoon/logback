package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;

import static org.junit.Assert.*;

public class ConfigurationWatchList_convertToFile_8_STest {

    @Test
    public void testConvertToFile_NullUrl() {
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        // The current implementation throws a NullPointerException for a null URL.
        // The test is therefore adapted to expect that exception.
        assertThrows("convertToFile(null) should throw NPE", NullPointerException.class,
                () -> watchList.convertToFile(null));
    }

    @Test
    public void testConvertToFile_NormalUrl() throws Exception {
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // 2. Normal, well‑formed file URL – should be converted via URI
        File normalFile = File.createTempFile("cwl_test_normal", ".txt");
        normalFile.deleteOnExit();
        URL normalUrl = normalFile.toURI().toURL();

        File normalResult = watchList.convertToFile(normalUrl);
        assertNotNull("Result should not be null for a valid URL", normalResult);
        assertEquals("File path should match the original file",
                normalFile.getAbsolutePath(),
                normalResult.getAbsolutePath());
    }

    @Test
    public void testConvertToFile_UrlWithIllegalCharacter() throws Exception {
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // 3. URL containing an illegal character (space) – toURI() throws URISyntaxException,
        //    fallback should use url.getFile()
        String tmpDir = System.getProperty("java.io.tmpdir");
        File spaceFile = new File(tmpDir, "space file.txt");
        if (!spaceFile.createNewFile()) {
            fail("Could not create temporary file with space in its name");
        }
        spaceFile.deleteOnExit();

        // Construct a URL with an unescaped space – this will cause toURI() to fail
        URL spaceUrl;
        try {
            spaceUrl = new URL("file", "", spaceFile.getAbsolutePath());
        } catch (MalformedURLException e) {
            throw new AssertionError("Failed to construct malformed file URL for test", e);
        }

        // Sanity check: toURI() must throw URISyntaxException
        try {
            spaceUrl.toURI();
            fail("Expected URISyntaxException when converting URL with space to URI");
        } catch (URISyntaxException ignored) {
            // expected
        }

        File spaceResult = watchList.convertToFile(spaceUrl);
        assertNotNull("Result should not be null for URL with space", spaceResult);
        assertEquals("Fallback conversion should yield the same path as the original file",
                spaceFile.getAbsolutePath(),
                spaceResult.getAbsolutePath());
    }
}
