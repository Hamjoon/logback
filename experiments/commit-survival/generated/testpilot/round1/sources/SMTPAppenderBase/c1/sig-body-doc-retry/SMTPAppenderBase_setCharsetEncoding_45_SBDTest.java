package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setCharsetEncoding_45_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code setCharsetEncoding} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        // -----------------------------------------------------------------
        // Abstract methods that SMTPAppenderBase requires to be implemented.
        // They are given trivial (null‑returning) implementations because they
        // are not relevant for the charset‑encoding test.
        // -----------------------------------------------------------------

        @Override
        protected Layout<Object> buildLayout() {
            return null;
        }

        @Override
        protected EventEvaluator<Object> buildEvaluator() {
            return null;
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            // The real implementation would create a PatternLayout based on the
            // supplied pattern. For the purpose of this test a null value is
            // sufficient.
            return null;
        }

        @Override
        public String getSubject() {
            return null;
        }

        @Override
        public String getFrom() {
            return null;
        }

        @Override
        public String getTo() {
            return null;
        }

        @Override
        public String getSMTPHost() {
            return null;
        }

        @Override
        public int getSMTPPort() {
            return 0;
        }

        @Override
        public boolean isSTARTTLS() {
            return false;
        }

        @Override
        public boolean isSSL() {
            return false;
        }

        @Override
        public String getUsername() {
            return null;
        }

        @Override
        public String getPassword() {
            return null;
        }

        // The start/stop methods are already concrete in AppenderBase, but we
        // override them as no‑ops to keep the test lightweight.
        @Override
        public void start() {
            // No‑op for the test
        }

        @Override
        public void stop() {
            // No‑op for the test
        }
    }

    @Test
    public void testSetCharsetEncoding() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify the default (before any explicit call) is null – the
        // implementation does not initialise it to a constant.
        assertNull("Default charsetEncoding should be null", appender.getCharsetEncoding());

        // Set a specific charset and verify the getter reflects the change.
        String expected = "ISO-8859-1";
        appender.setCharsetEncoding(expected);
        assertEquals("Charset encoding should be set to the supplied value",
                expected, appender.getCharsetEncoding());

        // Change it again to a different value to ensure mutability.
        String another = "UTF-16";
        appender.setCharsetEncoding(another);
        assertEquals("Charset encoding should be updated to the new value",
                another, appender.getCharsetEncoding());

        // Setting null should clear the value (the method does not guard against null).
        appender.setCharsetEncoding(null);
        assertNull("Charset encoding should be null after setting null", appender.getCharsetEncoding());
    }
}
