package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for the {@link SMTPAppenderBase#setCharsetEncoding(String)} method.
 *
 * The original test used {@code ch.qos.logback.classic.net.SMTPAppender},
 * which is not available in the current class‑path.  To keep the test
 * self‑contained we create a minimal concrete subclass of
 * {@link SMTPAppenderBase} that implements the required abstract
 * {@code append} method.  This allows us to exercise the charset handling
 * logic without pulling in the full classic module.
 */
public class SMTPAppenderBase_setCharsetEncoding_45_SDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase}
     * for testing purposes.  It simply discards any event object.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need the base class functionality.
        }
    }

    @Test
    public void testSetCharsetEncoding() {
        // Create a concrete instance of the test appender.
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify the default charset encoding is UTF‑8 as defined in CoreConstants.
        // Some Logback versions expose the constant as UTF_8, others as a literal.
        // Using the literal makes the test robust across versions.
        assertEquals("Default charset should be UTF-8",
                "UTF-8", appender.getCharsetEncoding());

        // Change the charset encoding to a different, valid value.
        String newEncoding = "ISO-8859-1";
        appender.setCharsetEncoding(newEncoding);
        assertEquals("Charset should be updated to the new value",
                newEncoding, appender.getCharsetEncoding());

        // Setting the charset to null should result in a null field (no validation in the setter).
        appender.setCharsetEncoding(null);
        assertNull("Charset should be null after setting null", appender.getCharsetEncoding());
    }
}
