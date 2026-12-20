package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Test that verifies the default charset encoding of {@link SMTPAppenderBase}
 * and that the setter works correctly.
 */
public class SMTPAppenderBase_setCharsetEncoding_45_SDTest {

    /**
     * Minimal concrete subclass of the abstract {@link SMTPAppenderBase}.
     * Only the abstract methods required for compilation are implemented.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public String getSubject() {
            return "dummy-subject";
        }

        @Override
        public String getFrom() {
            return "dummy-from@example.com";
        }

        @Override
        public String getSMTPHost() {
            return "localhost";
        }

        @Override
        public int getSMTPPort() {
            return 25;
        }

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public CyclicBufferTracker<Object> getCyclicBufferTracker() {
            return null;
        }

        /**
         * The only remaining abstract method in {@link SMTPAppenderBase}.
         * For the purpose of this test we can safely return {@code null}
         * because the method is never invoked.
         */
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            return null;
        }
    }

    @Test
    public void testSetCharsetEncoding() {
        DummySMTPAppender appender = new DummySMTPAppender();

        // Verify the default charset encoding is UTF-8 as defined by CoreConstants
        assertEquals(CoreConstants.UTF_8, appender.getCharsetEncoding());

        // Change the charset encoding and verify the change is reflected
        String newEncoding = "ISO-8859-1";
        appender.setCharsetEncoding(newEncoding);
        assertEquals(newEncoding, appender.getCharsetEncoding());
    }
}
