package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setCharsetEncoding(String)}.
 */
public class SMTPAppenderBase_setCharsetEncoding_45_SBDTest {

    /**
     * Verifies that the default charset encoding is {@code "UTF-8"} and that
     * calling {@code setCharsetEncoding} updates the protected {@code charsetEncoding}
     * field accordingly (including handling of {@code null} values).
     */
    @Test
    public void testSetCharsetEncoding() throws Exception {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        // This ensures the constructor (and field initialisers) are executed,
        // giving us the real default value.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for test
            }

            @Override
            public void start() {
                // no‑op for test
            }

            @Override
            public void stop() {
                // no‑op for test
            }
        };

        // Helper to read the protected field via reflection.
        Field charsetField = SMTPAppenderBase.class.getDeclaredField("charsetEncoding");
        charsetField.setAccessible(true);

        // 1. Verify the default value (as defined in the source code).
        Object defaultValue = charsetField.get(appender);
        assertEquals("Default charsetEncoding should be UTF-8", "UTF-8", defaultValue);

        // 2. Change the charset to a different, valid value.
        appender.setCharsetEncoding("ISO-8859-1");
        Object afterChange = charsetField.get(appender);
        assertEquals("charsetEncoding should be updated to ISO-8859-1", "ISO-8859-1", afterChange);

        // 3. Set the charset to null – the setter does not guard against null,
        //    so the field should become null.
        appender.setCharsetEncoding(null);
        Object afterNull = charsetField.get(appender);
        assertNull("charsetEncoding should be null after setting null", afterNull);
    }
}
