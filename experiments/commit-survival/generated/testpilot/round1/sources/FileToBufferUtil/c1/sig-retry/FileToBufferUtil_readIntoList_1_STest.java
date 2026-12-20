package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;   // <-- added import for the `is` matcher

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link FileToBufferUtil#readIntoList(File, List)}.
 */
public class FileToBufferUtil_readIntoList_1_STest {

    @Test
    public void testReadIntoList() throws Exception {
        // -------------------------------------------------
        // 1) Normal case – file exists and contains several lines
        // -------------------------------------------------
        // create a temporary file with known content
        File tempFile = File.createTempFile("FileToBufferUtilTest", ".txt");
        tempFile.deleteOnExit();
        List<String> linesToWrite = List.of("first line", "second line", "third line");
        Files.write(tempFile.toPath(), linesToWrite);

        // read the file into a fresh list
        List<String> result = new ArrayList<>();
        FileToBufferUtil.readIntoList(tempFile, result);

        // verify that the list now contains exactly the lines in order
        assertThat("The list should contain the file lines in order",
                result, Matchers.contains("first line", "second line", "third line"));

        // -------------------------------------------------
        // 2) Edge case – the target list already contains data
        // -------------------------------------------------
        List<String> prefilled = new ArrayList<>();
        prefilled.add("already there");
        FileToBufferUtil.readIntoList(tempFile, prefilled);
        // the original element should stay at index 0, new lines appended after it
        assertThat(prefilled.size(), is(4));
        assertEquals("already there", prefilled.get(0));
        assertEquals("first line", prefilled.get(1));
        assertEquals("second line", prefilled.get(2));
        assertEquals("third line", prefilled.get(3));

        // -------------------------------------------------
        // 3) Error case – file does not exist, expect IOException
        // -------------------------------------------------
        File missingFile = new File("nonexistent_" + System.nanoTime());
        List<String> emptyList = new ArrayList<>();
        try {
            FileToBufferUtil.readIntoList(missingFile, emptyList);
            fail("Expected IOException for a missing file");
        } catch (IOException e) {
            // expected path – nothing to do
            assertTrue(e.getMessage().contains("No such file"));
        }
    }
}
