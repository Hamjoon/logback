package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class FileNamePattern_convertMultipleArguments_9_STest {

    @Test
    public void testConvertMultipleArguments() {
        // pattern contains two conversion specifiers: a date (%d) and an index (%i)
        String pattern = "test-%d{yyyy-MM-dd}-%i.log";

        // create a FileNamePattern with a simple Context implementation
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, new ContextBase());
        // No need to call start() – the constructor already prepares the internal state.

        // Prepare arguments: epoch date (1970‑01‑01) and index 5
        Date epoch = new Date(0L);
        int index = 5;

        // Invoke the method under test
        String result = fileNamePattern.convertMultipleArguments(epoch, index);

        // Expected string after conversion
        String expected = "test-1970-01-01-5.log";

        assertEquals("The converted file name does not match the expected value.", expected, result);
    }
}
