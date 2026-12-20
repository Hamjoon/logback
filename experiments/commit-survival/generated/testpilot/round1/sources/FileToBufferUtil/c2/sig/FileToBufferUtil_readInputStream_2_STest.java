package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

// ch.qos.logback.core.testUtil.FileToBufferUtil
// static void readInputStream(InputStream is, List<String> stringList) throws IOException
public class FileToBufferUtil_readInputStream_2_STest {

    @Test
    public void testReadInputStream() throws IOException {
        // Prepare an InputStream containing three lines with different line endings
        String data = "first line\nsecond line\r\nthird line";
        InputStream is = new ByteArrayInputStream(data.getBytes("UTF-8"));

        // Destination list that will be filled by the utility method
        List<String> lines = new ArrayList<>();

        // Invoke the method under test
        FileToBufferUtil.readInputStream(is, lines);

        // Verify that all lines were read correctly
        assertEquals("Expected three lines to be read", 3, lines.size());
        assertEquals("first line", lines.get(0));
        assertEquals("second line", lines.get(1));
        assertEquals("third line", lines.get(2));
    }
}
