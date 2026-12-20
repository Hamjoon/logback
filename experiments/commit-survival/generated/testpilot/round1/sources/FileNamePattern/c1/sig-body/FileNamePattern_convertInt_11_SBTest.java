package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_convertInt_11_SBTest {

    @Test
    public void testConvertInt() {
        // Arrange: create a simple pattern that contains the %i placeholder
        Context context = new ContextBase();
        FileNamePattern fileNamePattern = new FileNamePattern("log-%i.txt", context);

        // Act: convert an integer value
        String result = fileNamePattern.convertInt(7);

        // Assert: the placeholder should be replaced by the integer value
        assertEquals("log-7.txt", result);
    }
}
