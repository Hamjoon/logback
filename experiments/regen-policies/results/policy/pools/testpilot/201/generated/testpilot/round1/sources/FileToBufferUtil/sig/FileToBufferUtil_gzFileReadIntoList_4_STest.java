package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.zip.GZIPOutputStream;

/**
 * Tests for {@link FileToBufferUtil#gzFileReadIntoList(File, List)}.
 */
public class FileToBufferUtil_gzFileReadIntoList_4_STest {

    @Test
    public void testGzFileReadIntoList() throws IOException {
        // Prepare test data
        List<String> expectedLines = Arrays.asList(
                "first line",
                "second line",
                "third line"
        );

        // Create a temporary gzipped file containing the expected lines
        Path tempGzPath = Files.createTempFile("gzFileReadTest", ".gz");
        try (OutputStream os = new GZIPOutputStream(Files.newOutputStream(tempGzPath))) {
            for (String line : expectedLines) {
                os.write((line + System.lineSeparator()).getBytes("UTF-8"));
            }
        }

        // Invoke the method under test
        List<String> actualLines = new ArrayList<>();
        FileToBufferUtil.gzFileReadIntoList(tempGzPath.toFile(), actualLines);

        // Verify the result
        assertThat("The lines read from the gzipped file should match the original lines",
                actualLines, is(expectedLines));

        // Clean up
        Files.deleteIfExists(tempGzPath);
    }
}
