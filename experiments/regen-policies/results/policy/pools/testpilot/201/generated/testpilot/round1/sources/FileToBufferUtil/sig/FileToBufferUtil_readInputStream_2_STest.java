package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link FileToBufferUtil#readInputStream(java.io.InputStream, java.util.List)}.
 */
public class FileToBufferUtil_readInputStream_2_STest {

    @Test
    public void testReadInputStream() throws IOException {
        // Prepare an InputStream containing three lines with different line endings.
        String content = "first line\nsecond line\r\nthird line";
        InputStream is = new ByteArrayInputStream(content.getBytes("UTF-8"));

        // The list that will receive the lines.
        List<String> lines = new ArrayList<>();

        // Invoke the method under test.
        FileToBufferUtil.readInputStream(is, lines);

        // Verify that exactly three lines were read and that the line terminators were stripped.
        assertEquals("Expected three lines to be read", 3, lines.size());
        assertThat(lines, Matchers.contains("first line", "second line", "third line"));
    }
}
