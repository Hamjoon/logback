package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class FileToBufferUtil_readInputStream_2_SBTest {

    @Test
    public void testReadInputStream() throws Exception {
        // Prepare a multi‑line string with a blank line and a trailing newline
        String data = "first line\n"   // line 1
                    + "\n"            // line 2 (empty)
                    + "third line\n"; // line 3 (ends with newline)

        // Convert the string to an InputStream
        InputStream is = new ByteArrayInputStream(data.getBytes("UTF-8"));

        // Destination list that will receive the lines
        List<String> result = new ArrayList<>();

        // Invoke the method under test
        FileToBufferUtil.readInputStream(is, result);

        // Verify that all lines have been read correctly
        assertEquals("Unexpected number of lines read", 3, result.size());
        assertEquals("first line", result.get(0));
        assertEquals("", result.get(1));               // the blank line
        assertEquals("third line", result.get(2));
    }
}
