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
public class FileToBufferUtil_regularReadIntoList_3_SBTest {

    @Test
    public void testRegularReadIntoList() throws IOException {
        // Prepare a temporary file with known content
        File tempFile = File.createTempFile("FileToBufferUtilTest", ".txt");
        tempFile.deleteOnExit(); // ensure cleanup in case of test failure

        List<String> expectedLines = new ArrayList<>();
        expectedLines.add("first line");
        expectedLines.add("second line");
        expectedLines.add("third line");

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
        assertThat("The number of lines read should match", actualLines, Matchers.hasSize(expectedLines.size()));
        assertThat("The content read should match the expected lines in order", actualLines, Matchers.contains(
                expectedLines.get(0),
                expectedLines.get(1),
                expectedLines.get(2)
        ));

        // Clean up the temporary file explicitly (deleteOnExit is a safety net)
        if (!tempFile.delete()) {
            // If deletion fails, it's not fatal for the test; just log to console.
            System.err.println("Warning: could not delete temporary file " + tempFile.getAbsolutePath());
        }
    }
}
