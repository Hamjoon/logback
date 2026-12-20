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
import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;

public class FileToBufferUtil_readIntoList_1_SBTest {

    @Test
    public void testReadIntoList() throws IOException {
        // Arrange: create a temporary regular file with known content
        Path tempPath = Files.createTempFile("FileToBufferUtilTest", ".txt");
        List<String> expectedLines = Arrays.asList("first line", "second line", "third line");
        Files.write(tempPath, expectedLines);

        File tempFile = tempPath.toFile();
        List<String> actualLines = new ArrayList<>();

        try {
            // Act: invoke the method under test
            FileToBufferUtil.readIntoList(tempFile, actualLines);
        } finally {
            // Clean up the temporary file
            Files.deleteIfExists(tempPath);
        }

        // Assert: the list should contain exactly the lines written to the file, in order
        assertThat(actualLines, Matchers.contains("first line", "second line", "third line"));
        assertEquals("Number of lines read should match", expectedLines.size(), actualLines.size());
    }
}
