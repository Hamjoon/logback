package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link FileToBufferUtil#readInputStream(java.io.InputStream, java.util.List)}.
 */
public class FileToBufferUtil_readInputStream_2_SBTest {

    @Test
    public void testReadInputStream() throws Exception {
        // Prepare a multi‑line string with different line terminators.
        String data = "first line\nsecond line\r\nthird line";
        byte[] bytes = data.getBytes("UTF-8");

        // Spy on the InputStream so we can verify that close() is invoked.
        InputStream rawStream = new ByteArrayInputStream(bytes);
        InputStream spyStream = Mockito.spy(rawStream);

        // Destination list that will receive the lines.
        List<String> lines = new ArrayList<>();

        // Exercise the method under test.
        FileToBufferUtil.readInputStream(spyStream, lines);

        // Verify that the stream was closed.
        Mockito.verify(spyStream).close();

        // Verify that exactly three lines were read and that they match the expected content.
        assertEquals("Expected three lines to be read", 3, lines.size());
        assertThat(lines, Matchers.contains("first line", "second line", "third line"));
    }
}
