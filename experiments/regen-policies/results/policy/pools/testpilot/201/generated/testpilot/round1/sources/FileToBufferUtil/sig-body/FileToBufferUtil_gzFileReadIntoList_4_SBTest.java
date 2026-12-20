package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.util.*;
import java.util.zip.GZIPOutputStream;

public class FileToBufferUtil_gzFileReadIntoList_4_SBTest {

    @Test
    public void testGzFileReadIntoList() throws Exception {
        // Prepare test data
        List<String> expectedLines = Arrays.asList(
                "first line",
                "second line",
                "third line"
        );

        // Create a temporary gzipped file containing the test data
        File tempGzFile = File.createTempFile("gzFileReadIntoListTest", ".gz");
        tempGzFile.deleteOnExit();

        try (FileOutputStream fos = new FileOutputStream(tempGzFile);
             GZIPOutputStream gzos = new GZIPOutputStream(fos);
             OutputStreamWriter osw = new OutputStreamWriter(gzos, "UTF-8");
             BufferedWriter writer = new BufferedWriter(osw)) {

            for (String line : expectedLines) {
                writer.write(line);
                writer.newLine(); // ensure each line ends with a line separator
            }
        }

        // Invoke the method under test
        List<String> actualLines = new ArrayList<>();
        FileToBufferUtil.gzFileReadIntoList(tempGzFile, actualLines);

        // Verify the result
        assertEquals("Number of lines read should match", expectedLines.size(), actualLines.size());
        assertEquals("Content of lines should match", expectedLines, actualLines);
    }
}
