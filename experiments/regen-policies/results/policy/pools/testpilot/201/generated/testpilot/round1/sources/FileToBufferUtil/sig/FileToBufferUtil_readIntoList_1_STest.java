package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link FileToBufferUtil#readIntoList(File, List)}.
 */
public class FileToBufferUtil_readIntoList_1_STest {

    @Test
    public void testReadIntoList() throws IOException {
        // Prepare a temporary file with known content
        File tempFile = File.createTempFile("FileToBufferUtilTest", ".txt");
        tempFile.deleteOnExit();

        List<String> linesToWrite = List.of(
                "first line",
                "second line",
                "third line"
        );
        Files.write(tempFile.toPath(), linesToWrite, StandardCharsets.UTF_8);

        // Prepare a list that already contains an element to verify appending behavior
        List<String> resultList = new ArrayList<>();
        resultList.add("already present");

        // Invoke the method under test
        FileToBufferUtil.readIntoList(tempFile, resultList);

        // Verify that the original element is still present and the file lines were appended in order
        assertEquals("List size should be 4 (1 pre‑existing + 3 file lines)", 4, resultList.size());
        assertThat(resultList, Matchers.contains(
                "already present",
                "first line",
                "second line",
                "third line"
        ));
    }
}
