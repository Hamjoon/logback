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

/**
 * Tests for {@link FileToBufferUtil#readIntoList(File, List)}.
 */
public class FileToBufferUtil_readIntoList_1_SBTest {

    @Test
    public void testReadIntoList() throws IOException {
        // Prepare a temporary file with known content
        Path tempPath = Files.createTempFile("FileToBufferUtilTest", ".txt");
        File tempFile = tempPath.toFile();
        tempFile.deleteOnExit();

        List<String> expectedLines = List.of("first line", "second line", "third line");
        Files.write(tempPath, expectedLines);

        // Invoke the method under test
        List<String> actualLines = new ArrayList<>();
        FileToBufferUtil.readIntoList(tempFile, actualLines);

        // Verify that the lines were read correctly and in order
        assertThat("Number of lines read", actualLines, Matchers.hasSize(expectedLines.size()));
        assertThat("Content of lines", actualLines, Matchers.contains(expectedLines.toArray()));
    }
}
