package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link FileToBufferUtil#regularReadIntoList(File, List)}.
 */
public class FileToBufferUtil_regularReadIntoList_3_STest {

    @Test
    public void testRegularReadIntoList() throws IOException {
        // Prepare a temporary file with known content
        File tempFile = File.createTempFile("FileToBufferUtilTest", ".txt");
        tempFile.deleteOnExit();

        List<String> expectedLines = new ArrayList<>();
        expectedLines.add("first line");
        expectedLines.add("second line");
        expectedLines.add("third line with spaces   ");
        expectedLines.add(""); // empty line
        expectedLines.add("final line");

        try (FileWriter writer = new FileWriter(tempFile)) {
            for (String line : expectedLines) {
                writer.write(line);
                writer.write(System.lineSeparator());
            }
        }

        // Invoke the method under test
        List<String> actualLines = new ArrayList<>();
        FileToBufferUtil.regularReadIntoList(tempFile, actualLines);

        // Verify that the lines were read correctly and in order
        assertThat("Number of lines read should match", actualLines, Matchers.hasSize(expectedLines.size()));
        assertThat("Content of lines should match", actualLines, Matchers.contains(expectedLines.toArray()));
    }
}
