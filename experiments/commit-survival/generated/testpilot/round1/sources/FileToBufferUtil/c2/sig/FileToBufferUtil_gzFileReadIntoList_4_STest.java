package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.*;
import java.util.*;
import java.util.zip.GZIPOutputStream;

/**
 * Tests for {@link FileToBufferUtil#gzFileReadIntoList(File, List)}.
 */
public class FileToBufferUtil_gzFileReadIntoList_4_STest {

    @Test
    public void testGzFileReadIntoList() throws Exception {
        // Prepare test data
        List<String> expectedLines = Arrays.asList(
                "first line",
                "second line",
                "third line"
        );

        // Create a temporary gzipped file containing the expected lines
        File tempGzFile = File.createTempFile("gzFileReadIntoListTest", ".gz");
        tempGzFile.deleteOnExit();

        try (FileOutputStream fos = new FileOutputStream(tempGzFile);
             GZIPOutputStream gos = new GZIPOutputStream(fos);
             OutputStreamWriter osw = new OutputStreamWriter(gos, "UTF-8");
             BufferedWriter bw = new BufferedWriter(osw)) {

            for (String line : expectedLines) {
                bw.write(line);
                bw.newLine(); // ensure platform‑independent line separator
            }
        }

        // Invoke the method under test
        List<String> actualLines = new ArrayList<>();
        FileToBufferUtil.gzFileReadIntoList(tempGzFile, actualLines);

        // Verify the result
        assertThat("Number of lines read", actualLines, Matchers.hasSize(expectedLines.size()));
        assertThat("Content of lines", actualLines, Matchers.contains(expectedLines.toArray()));
    }
}
