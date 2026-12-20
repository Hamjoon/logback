package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class FileToBufferUtil_regularReadIntoList_3_STest {

    @Test
    public void testRegularReadIntoList() throws IOException {
        // Arrange: create a temporary file with known content
        Path tempPath = Files.createTempFile("logback-test-", ".txt");
        File tempFile = tempPath.toFile();
        List<String> expectedLines = List.of("first line", "second line", "third line");
        Files.write(tempPath, expectedLines);

        // Act: read the file into a list using the method under test
        List<String> actualLines = new ArrayList<>();
        FileToBufferUtil.regularReadIntoList(tempFile, actualLines);

        // Assert: the list contains exactly the lines written, in order
        assertThat("Number of lines read", actualLines, hasSize(expectedLines.size()));
        assertThat("Content of lines", actualLines, contains(expectedLines.toArray()));

        // Clean up
        Files.deleteIfExists(tempPath);
    }
}
