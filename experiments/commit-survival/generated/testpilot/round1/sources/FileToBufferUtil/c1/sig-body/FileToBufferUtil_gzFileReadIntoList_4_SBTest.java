package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.GZIPOutputStream;

/**
 * Tests for {@link FileToBufferUtil#gzFileReadIntoList(File, List)}.
 */
public class FileToBufferUtil_gzFileReadIntoList_4_SBTest {

    @Test
    public void testGzFileReadIntoList() throws Exception {
        // Prepare test data
        List<String> expectedLines = Arrays.asList("first line", "second line", "third line");
        Path tempGzPath = Files.createTempFile("testFile", ".gz");

        // Write the expected lines into a gzipped file
        try (OutputStream fos = Files.newOutputStream(tempGzPath);
             GZIPOutputStream gzos = new GZIPOutputStream(fos);
             BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(gzos, "UTF-8"))) {
            for (String line : expectedLines) {
                writer.write(line);
                writer.newLine();
            }
        }

        // Invoke the method under test
        List<String> actualLines = new ArrayList<>();
        FileToBufferUtil.gzFileReadIntoList(tempGzPath.toFile(), actualLines);

        // Verify the result
        assertThat("The number of lines read should match", actualLines, Matchers.hasSize(expectedLines.size()));
        assertThat("The content of the lines should be exactly as written", actualLines, Matchers.contains(expectedLines.toArray()));

        // Clean up
        Files.deleteIfExists(tempGzPath);
    }
}
