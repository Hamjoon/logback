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
import java.util.Arrays;
import java.util.List;

/**
 * Test class for {@link FileToBufferUtil#readIntoList(File, List)}.
 */
public class FileToBufferUtil_readIntoList_1_STest {

    @Test
    public void testReadIntoList() throws IOException {
        // Prepare a temporary file with known content
        Path tempPath = Files.createTempFile("FileToBufferUtilTest", ".txt");
        List<String> expectedLines = Arrays.asList(
                "first line",
                "second line",
                "third line"
        );
        Files.write(tempPath, expectedLines);

        File tempFile = tempPath.toFile();
        List<String> actualLines = new ArrayList<>();

        // Invoke the method under test
        FileToBufferUtil.readIntoList(tempFile, actualLines);

        // Verify that the lines were read correctly and in order
        assertEquals("Number of lines read should match", expectedLines.size(), actualLines.size());
        assertThat("Content of the list should match the file lines in order",
                actualLines, Matchers.contains("first line", "second line", "third line"));

        // Clean up the temporary file
        Files.deleteIfExists(tempPath);
    }
}
