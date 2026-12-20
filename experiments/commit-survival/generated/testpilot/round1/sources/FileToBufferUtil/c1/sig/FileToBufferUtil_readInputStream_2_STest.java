package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link FileToBufferUtil#readInputStream(java.io.InputStream, java.util.List)}.
 */
public class FileToBufferUtil_readInputStream_2_STest {

    @Test
    public void testReadInputStream() throws Exception {
        // Prepare an InputStream containing three lines with mixed line endings.
        String data = "first line\r\nsecond line\nthird line";
        InputStream is = new ByteArrayInputStream(data.getBytes(StandardCharsets.UTF_8));

        // Destination list that will be filled by the method under test.
        List<String> lines = new ArrayList<>();

        // Invoke the method.
        FileToBufferUtil.readInputStream(is, lines);

        // Verify that exactly three lines were read and that they match the expected content.
        assertEquals("Unexpected number of lines read", 3, lines.size());
        assertThat("Lines content mismatch", lines, Matchers.contains("first line", "second line", "third line"));
    }
}
