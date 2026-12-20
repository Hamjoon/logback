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
        FileNamePattern fileNamePattern = new FileNamePattern("test-%i.log", context);

        // Act & Assert: verify that various integer values are correctly substituted
        assertEquals("test-0.log", fileNamePattern.convertInt(0));
        assertEquals("test-7.log", fileNamePattern.convertInt(7));
        assertEquals("test-12345.log", fileNamePattern.convertInt(12345));
        assertEquals("test--5.log", fileNamePattern.convertInt(-5)); // negative numbers keep the sign
    }
}
