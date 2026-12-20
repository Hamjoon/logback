package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.GZIPOutputStream;

/**
 * Tests for {@link FileToBufferUtil#gzFileReadIntoList(File, List)}.
 */
public class FileToBufferUtil_gzFileReadIntoList_4_STest {

    @Test
    public void testGzFileReadIntoList() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary gzipped file with known content.
        Path tempPath = Files.createTempFile("gzTest", ".gz");
        File gzFile = tempPath.toFile();
        List<String> expectedLines = Arrays.asList("first line", "second line", "third line");

        try (OutputStream fos = Files.newOutputStream(tempPath);
             GZIPOutputStream gos = new GZIPOutputStream(fos);
             BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(gos, "UTF-8"))) {
            for (String line : expectedLines) {
                writer.write(line);
                writer.newLine();
            }
        }

        // Prepare the list that will receive the lines.
        List<String> actualLines = new ArrayList<>();

        // ----- Act -----------------------------------------------------------
        FileToBufferUtil.gzFileReadIntoList(gzFile, actualLines);

        // ----- Assert --------------------------------------------------------
        // Verify that the list now contains exactly the lines we wrote.
        assertThat("Number of lines read", actualLines, hasSize(expectedLines.size()));
        assertThat("Content of lines", actualLines, contains(expectedLines.toArray()));

        // Clean up the temporary file.
        Files.deleteIfExists(tempPath);
    }
}
