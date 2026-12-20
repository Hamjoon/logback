package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link FileToBufferUtil#readIntoList(File, List)}.
 */
public class FileToBufferUtil_readIntoList_1_STest {

    @Test
    public void testReadIntoList() throws IOException {
        // Prepare a temporary file with known content
        File tempFile = File.createTempFile("FileToBufferUtilTest", ".txt");
        tempFile.deleteOnExit();

        List<String> expectedLines = new ArrayList<>();
        expectedLines.add("first line");
        expectedLines.add("second line");
        expectedLines.add("third line with spaces   ");
        expectedLines.add(""); // empty line
        expectedLines.add("final line");

        // Write the lines to the file using the platform's line separator
        try (FileWriter writer = new FileWriter(tempFile)) {
            for (int i = 0; i < expectedLines.size(); i++) {
                writer.write(expectedLines.get(i));
                // Do not add a line separator after the last line to mimic typical file endings
                if (i < expectedLines.size() - 1) {
                    writer.write(System.lineSeparator());
                }
            }
        }

        // Invoke the method under test
        List<String> actualLines = new ArrayList<>();
        FileToBufferUtil.readIntoList(tempFile, actualLines);

        // Verify that the content was read correctly
        assertEquals("Number of lines read should match", expectedLines.size(), actualLines.size());
        for (int i = 0; i < expectedLines.size(); i++) {
            assertEquals("Line " + i + " should match", expectedLines.get(i), actualLines.get(i));
        }
    }
}
