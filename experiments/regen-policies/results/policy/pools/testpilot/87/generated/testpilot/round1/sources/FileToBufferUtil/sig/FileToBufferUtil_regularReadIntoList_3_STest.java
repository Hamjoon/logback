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
        Path tempPath = Files.createTempFile("FileToBufferUtilTest", ".txt");
        File tempFile = tempPath.toFile();
        try {
            List<String> linesToWrite = List.of("first line", "second line", "third line");
            Files.write(tempPath, linesToWrite, StandardCharsets.UTF_8);

            // The list that will receive the file content
            List<String> result = new ArrayList<>();

            // Invoke the method under test
            FileToBufferUtil.regularReadIntoList(tempFile, result);

            // Verify that all lines were read in the correct order
            assertThat("Result list should contain exactly the lines from the file in order",
                    result, Matchers.contains("first line", "second line", "third line"));
            // Also verify that the size matches
            assertEquals("Result list size should match number of lines", linesToWrite.size(), result.size());
        } finally {
            // Clean up the temporary file
            Files.deleteIfExists(tempPath);
        }
    }
}
