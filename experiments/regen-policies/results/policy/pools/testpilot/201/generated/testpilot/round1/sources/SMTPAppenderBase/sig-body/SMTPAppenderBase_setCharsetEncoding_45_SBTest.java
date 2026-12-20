package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#setCharsetEncoding(String)}.
 */
public class SMTPAppenderBase_setCharsetEncoding_45_SBTest {

    /**
     * Verifies that {@code setCharsetEncoding} correctly stores the provided value
     * and that the corresponding getter returns the same value.
     */
    @Test
    public void testSetCharsetEncoding() {
        // Create a real‑method mock of the abstract class so that we can call the
        // concrete setter/getter without needing a concrete subclass implementation.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // 1. Normal non‑null charset
        String charset = "UTF-8";
        appender.setCharsetEncoding(charset);
        assertEquals("Charset should be stored exactly as set", charset, appender.getCharsetEncoding());

        // 2. Null charset (allowed by the implementation)
        appender.setCharsetEncoding(null);
        assertNull("Charset should be null after setting null", appender.getCharsetEncoding());
    }
}
