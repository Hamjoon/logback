package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class FileToBufferUtil_regularReadIntoList_3_SBTest {

    @Test
    public void testRegularReadIntoList() throws Exception {
        // Arrange: create a temporary file with known content
        File tempFile = File.createTempFile("FileToBufferUtilTest", ".txt");
        tempFile.deleteOnExit();
        try (PrintWriter writer = new PrintWriter(tempFile, "UTF-8")) {
            writer.println("first line");
            writer.println("second line");
            writer.println("third line");
        }

        List<String> result = new ArrayList<>();

        // Act: invoke the method under test
        FileToBufferUtil.regularReadIntoList(tempFile, result);

        // Assert: verify that all lines were read in order
        assertEquals("Expected three lines to be read", 3, result.size());
        assertThat(result, Matchers.contains("first line", "second line", "third line"));
    }
}
