package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBufferTracker;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setCharsetEncoding_45_SBDTest {

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} that exposes the
     * protected {@code charsetEncoding} field via a public getter. All abstract
     * methods are stubbed because they are not needed for this test.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override public String getSubject() { return null; }
        @Override public String getFrom() { return null; }
        @Override public String getTo() { return null; }
        @Override public String getCc() { return null; }
        @Override public String getBcc() { return null; }
        @Override public String getSMTPHost() { return null; }
        @Override public int getSMTPPort() { return 0; }
        @Override public String getSMTPUsername() { return null; }
        @Override public String getSMTPPassword() { return null; }
        @Override public boolean getSSL() { return false; }
        @Override public boolean getSTARTTLS() { return false; }
        @Override public Layout<Object> getLayout() { return null; }
        @Override public EventEvaluator<Object> getEvaluator() { return null; }
        @Override public int getBufferSize() { return 0; }
        @Override public CyclicBufferTracker<Object> getCyclicBufferTracker() { return null; }
        @Override public String getContentType() { return null; }
        @Override public Layout<Object> getSubjectLayout() { return null; }
        @Override public EventEvaluator<Object> getSubjectEvaluator() { return null; }
        @Override public String getSubjectPattern() { return null; }
        @Override public PatternLayoutBase<Object> getSubjectPatternLayout() { return null; }
        @Override public Object getSubjectPatternLayoutEncoder() { return null; }
        @Override public Class<?> getSubjectPatternLayoutEncoderClass() { return null; }
        @Override public String getSubjectPatternLayoutEncoderClassName() { return null; }

        /** Expose the protected field for verification. */
        public String getCharsetEncoding() {
            return this.charsetEncoding;
        }
    }

    @Test
    public void testSetCharsetEncoding() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify the default encoding defined by CoreConstants.UTF8_CHARSET ("UTF-8")
        assertEquals(CoreConstants.UTF8_CHARSET, appender.getCharsetEncoding());

        // Change the encoding to a different, valid charset and verify the change.
        String newEncoding = "ISO-8859-1";
        appender.setCharsetEncoding(newEncoding);
        assertEquals(newEncoding, appender.getCharsetEncoding());

        // Setting the encoding to null should store null (the method does not guard against it).
        appender.setCharsetEncoding(null);
        assertNull(appender.getCharsetEncoding());
    }
}
