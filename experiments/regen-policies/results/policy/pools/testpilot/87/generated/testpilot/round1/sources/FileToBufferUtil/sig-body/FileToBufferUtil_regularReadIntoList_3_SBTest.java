package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class FileToBufferUtil_regularReadIntoList_3_SBTest {

    @Test
    public void testRegularReadIntoList() throws IOException {
        // Prepare temporary file with known content
        Path tempPath = Files.createTempFile("logback-test", ".txt");
        File tempFile = tempPath.toFile();
        tempFile.deleteOnExit();

        List<String> expectedLines = new ArrayList<>();
        expectedLines.add("first line");
        expectedLines.add("second line");
        expectedLines.add("third line");
        // Write lines using the platform default line separator
        Files.write(tempPath, expectedLines);

        // Invoke the method under test
        List<String> actualLines = new ArrayList<>();
        FileToBufferUtil.regularReadIntoList(tempFile, actualLines);

        // Verify that the lines were read correctly and in order
        assertEquals("Number of lines read should match", expectedLines.size(), actualLines.size());
        assertEquals("Content of lines should match", expectedLines, actualLines);
    }
}
