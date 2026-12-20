package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link FileToBufferUtil#regularReadIntoList(File, List)}.
 */
public class FileToBufferUtil_regularReadIntoList_3_STest {

    @Test
    public void testRegularReadIntoList() throws IOException {
        // Prepare a temporary file with known content
        Path tempPath = Files.createTempFile("logback-test-", ".txt");
        File tempFile = tempPath.toFile();
        try {
            List<String> expectedLines = List.of(
                    "first line",
                    "second line",
                    "third line with spaces   ",
                    "",
                    "final line"
            );
            // Write the lines using the platform default line separator
            Files.write(tempPath, expectedLines, StandardCharsets.UTF_8);

            // Invoke the method under test
            List<String> actualLines = new ArrayList<>();
            FileToBufferUtil.regularReadIntoList(tempFile, actualLines);

            // Verify that the list contains exactly the lines we wrote
            assertThat("The read lines should match the written lines in order",
                    actualLines, Matchers.contains(expectedLines.toArray()));
        } finally {
            // Clean up the temporary file
            Files.deleteIfExists(tempPath);
        }
    }
}
