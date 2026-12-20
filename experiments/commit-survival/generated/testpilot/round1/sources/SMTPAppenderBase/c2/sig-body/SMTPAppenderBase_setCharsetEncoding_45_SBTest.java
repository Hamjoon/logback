package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setCharsetEncoding_45_SBTest {

    @Test
    public void testSetCharsetEncoding() {
        // Create a real‑method mock of the abstract SMTPAppenderBase.
        // The mock will invoke the actual implementation of non‑abstract methods
        // (including setCharsetEncoding and getCharsetEncoding) while leaving abstract
        // methods unimplemented (they are never called in this test).
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Initially the charsetEncoding should be null.
        assertNull("Initial charsetEncoding must be null", appender.getCharsetEncoding());

        // Set a concrete charset and verify the getter returns the same value.
        String charset1 = "UTF-8";
        appender.setCharsetEncoding(charset1);
        assertEquals("charsetEncoding should be set to UTF-8", charset1, appender.getCharsetEncoding());

        // Change the charset to another value.
        String charset2 = "ISO-8859-1";
        appender.setCharsetEncoding(charset2);
        assertEquals("charsetEncoding should be updated to ISO-8859-1", charset2, appender.getCharsetEncoding());

        // Setting the charset to null should clear the field.
        appender.setCharsetEncoding(null);
        assertNull("charsetEncoding should be null after setting null", appender.getCharsetEncoding());
    }
}
