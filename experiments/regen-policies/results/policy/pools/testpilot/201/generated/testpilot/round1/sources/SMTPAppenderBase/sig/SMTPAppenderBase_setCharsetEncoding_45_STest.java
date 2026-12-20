package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setCharsetEncoding_45_STest {

    @Test
    public void testSetCharsetEncoding() throws Exception {
        // Create a concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }
        };

        // Verify the initial state (both fields should be null)
        assertNull(getField(appender, "charsetEncoding"));
        assertNull(getField(appender, "charset"));

        // Set a valid charset encoding
        appender.setCharsetEncoding("UTF-8");

        // Verify that the internal String field was updated
        String charsetEncoding = (String) getField(appender, "charsetEncoding");
        assertEquals("UTF-8", charsetEncoding);

        // Verify that the internal Charset field was created correctly
        Charset charset = (Charset) getField(appender, "charset");
        assertEquals(StandardCharsets.UTF_8, charset);
    }

    /**
     * Utility method to read a private (or package‑private) field via reflection.
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
