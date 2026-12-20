package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class FileToBufferUtil_readInputStream_2_SBTest {

    @Test
    public void testReadInputStream() throws Exception {
        // ----- Normal case: several lines with different line endings -----
        String data = "first line\nsecond line\r\nthird line\n";
        InputStream normalStream = new ByteArrayInputStream(data.getBytes(StandardCharsets.UTF_8));
        List<String> normalResult = new ArrayList<>();

        FileToBufferUtil.readInputStream(normalStream, normalResult);

        assertEquals("Expected three lines to be read", 3, normalResult.size());
        assertEquals("first line", normalResult.get(0));
        assertEquals("second line", normalResult.get(1));
        assertEquals("third line", normalResult.get(2));

        // ----- Edge case: empty input stream -----
        InputStream emptyStream = new ByteArrayInputStream(new byte[0]);
        List<String> emptyResult = new ArrayList<>();

        FileToBufferUtil.readInputStream(emptyStream, emptyResult);

        assertTrue("Result list should be empty for an empty stream", emptyResult.isEmpty());

        // ----- Exceptional case: InputStream that throws IOException -----
        InputStream failingStream = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("forced failure");
            }
        };
        List<String> failingResult = new ArrayList<>();

        try {
            FileToBufferUtil.readInputStream(failingStream, failingResult);
            fail("Expected IOException to be propagated");
        } catch (IOException e) {
            assertEquals("forced failure", e.getMessage());
        }
    }
}
