package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FileToBufferUtil_regularReadIntoList_3_SBTest {

    @Test
    public void testRegularReadIntoList() throws Exception {
        // Arrange: create a temporary file with known content
        Path tempPath = Files.createTempFile("FileToBufferUtilTest", ".txt");
        List<String> expectedLines = Arrays.asList("first line", "second line", "third line");
        Files.write(tempPath, expectedLines, StandardCharsets.UTF_8);
        File tempFile = tempPath.toFile();

        // Act: read the file into a list using the method under test
        List<String> actualLines = new ArrayList<>();
        FileToBufferUtil.regularReadIntoList(tempFile, actualLines);

        // Assert: the list should contain exactly the lines written, in order
        assertThat(actualLines, Matchers.contains("first line", "second line", "third line"));

        // Clean up the temporary file
        Files.deleteIfExists(tempPath);
    }
}
