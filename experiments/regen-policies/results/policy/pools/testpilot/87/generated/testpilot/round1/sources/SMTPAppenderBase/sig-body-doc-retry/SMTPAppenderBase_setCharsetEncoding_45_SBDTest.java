package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setCharsetEncoding_45_SBDTest {

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} that only implements the
     * abstract methods required for instantiation. It also exposes the protected
     * {@code charsetEncoding} field via a public getter so the test can verify
     * the behaviour of {@code setCharsetEncoding}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        /** Required abstract method – not needed for this test, so return {@code null}. */
        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }

        /** Required abstract method – not needed for this test, so return {@code null}. */
        @Override
        protected PatternLayoutBase<Object> makeNewSubjectPatternLayout(String pattern) {
            return null;
        }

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
