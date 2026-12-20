package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.spi.EventEvaluator;

/**
 * Test for {@link SMTPAppenderBase#setCharsetEncoding(String)} and
 * {@link SMTPAppenderBase#getCharsetEncoding()}.
 *
 * The original test tried to use {@code ch.qos.logback.classic.net.SMTPAppender},
 * which is not available in the core module.  To keep the test self‑contained we
 * provide a minimal concrete subclass of {@link SMTPAppenderBase} that supplies
 * dummy implementations for the abstract methods.
 */
public class SMTPAppenderBase_setCharsetEncoding_45_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} required for
     * testing the charset handling logic.
     */
    private static class DummyAppender extends SMTPAppenderBase<Object> {

        @Override public String getSubject() { return null; }
        @Override public String getFrom() { return null; }
        @Override public String[] getTo() { return null; }
        @Override public String[] getCc() { return null; }
        @Override public String[] getBcc() { return null; }
        @Override public String getSMTPHost() { return null; }
        @Override public int getSMTPPort() { return 0; }
        @Override public String getUsername() { return null; }
        @Override public String getPassword() { return null; }
        @Override public Layout<Object> getLayout() { return null; }
        @Override public EventEvaluator<Object> getEvaluator() { return null; }
        @Override public int getBufferSize() { return 0; }
        @Override public CyclicBufferTracker<Object> getCyclicBufferTracker() { return null; }
    }

    @Test
    public void testSetCharsetEncoding() {
        // Use the concrete DummyAppender which extends SMTPAppenderBase
        DummyAppender appender = new DummyAppender();

        // Initially the charsetEncoding should be null
        assertNull("Initial charsetEncoding should be null", appender.getCharsetEncoding());

        // Set a valid charset and verify it is stored correctly
        String charset = "UTF-8";
        appender.setCharsetEncoding(charset);
        assertEquals("CharsetEncoding should be set to the provided value", charset, appender.getCharsetEncoding());

        // Setting the charset to null should clear the stored value
        appender.setCharsetEncoding(null);
        assertNull("CharsetEncoding should be null after setting null", appender.getCharsetEncoding());
    }
}
