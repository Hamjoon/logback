package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setCharsetEncoding_45_STest {

    @Test
    public void testSetCharsetEncoding() throws Exception {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Not needed for this test – return a dummy value
                return null;
            }
        };

        // Helper to read the protected charsetEncoding field via reflection
        Field charsetField = SMTPAppenderBase.class.getDeclaredField("charsetEncoding");
        charsetField.setAccessible(true);

        // Initially the field should be null
        assertNull(charsetField.get(appender));

        // Set a valid charset and verify the field is updated
        appender.setCharsetEncoding("UTF-8");
        assertEquals("UTF-8", charsetField.get(appender));

        // Set another charset and verify the change
        appender.setCharsetEncoding("ISO-8859-1");
        assertEquals("ISO-8859-1", charsetField.get(appender));

        // Setting null should clear the field (Logback treats null as “use default”)
        appender.setCharsetEncoding(null);
        assertNull(charsetField.get(appender));
    }
}
