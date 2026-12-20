package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.net.URL;

/**
 * Tests for {@link ConfigurationWatchList#convertToFile(java.net.URL)}.
 */
public class ConfigurationWatchList_convertToFile_8_STest {

    @Test
    public void testConvertToFile_NormalUrl() throws Exception {
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // --------------------------------------------------------------------
        // 1. Normal URL that can be converted to a URI without exception.
        // --------------------------------------------------------------------
        File tempFile = File.createTempFile("cwlTest", ".txt");
        tempFile.deleteOnExit();
        URL normalUrl = tempFile.toURI().toURL();

        File convertedNormal = watchList.convertToFile(normalUrl);
        assertNotNull("Conversion of a valid URL should not return null", convertedNormal);
        assertEquals("File path should match the original temporary file",
                tempFile.getAbsolutePath(),
                convertedNormal.getAbsolutePath());
    }

    @Test
    public void testConvertToFile_BadUrl() throws Exception {
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // --------------------------------------------------------------------
        // 2. URL that triggers URISyntaxException inside convertToFile.
        //    Constructed with an unescaped space in the path.
        // --------------------------------------------------------------------
        URL badUrl = new URL("file", "", "/tmp/space test.txt");
        File convertedBad = watchList.convertToFile(badUrl);
        assertNotNull("Conversion of a URL causing URISyntaxException should not return null", convertedBad);
        // The fallback uses URL.getFile(), which preserves the raw path.
        assertThat("Fallback conversion should retain the raw path with space",
                convertedBad.getPath(),
                Matchers.endsWith("space test.txt"));
    }

    @Test
    public void testConvertToFile_NullUrl() {
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // --------------------------------------------------------------------
        // 3. Null URL should result in a NullPointerException (as per current implementation).
        // --------------------------------------------------------------------
        try {
            watchList.convertToFile(null);
            fail("Expected NullPointerException when passing null URL");
        } catch (NullPointerException e) {
            // Expected exception – test passes.
        }
    }
}
