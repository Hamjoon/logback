package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.zip.GZIPOutputStream;

public class FileToBufferUtil_gzFileReadIntoList_4_STest {

    @Test
    public void testGzFileReadIntoList() throws Exception {
        // Prepare test data
        List<String> expectedLines = Arrays.asList(
                "first line",
                "second line",
                "third line"
        );

        // Create a temporary gzipped file containing the test lines
        File tempGzFile = Files.createTempFile("gzFileReadTest", ".gz").toFile();
        tempGzFile.deleteOnExit();

        try (FileOutputStream fos = new FileOutputStream(tempGzFile);
             GZIPOutputStream gos = new GZIPOutputStream(fos);
             OutputStreamWriter osw = new OutputStreamWriter(gos, StandardCharsets.UTF_8);
             BufferedWriter writer = new BufferedWriter(osw)) {

            for (String line : expectedLines) {
                writer.write(line);
                writer.newLine(); // ensure each line ends with a newline
            }
        }

        // Invoke the method under test
        List<String> actualLines = new ArrayList<>();
        FileToBufferUtil.gzFileReadIntoList(tempGzFile, actualLines);

        // Verify that the lines were read correctly and in order
        assertEquals("Number of lines read should match", expectedLines.size(), actualLines.size());
        assertEquals("Content of lines should match", expectedLines, actualLines);
    }
}
