package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getFrom_9_SDTest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase to allow instantiation.
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public void start() {
            // no‑op for testing
        }

        @Override
        public void stop() {
            // no‑op for testing
        }

        /**
         * The abstract method required by {@link SMTPAppenderBase}.
         * For the purpose of this test we return a simple {@link PatternLayout}
         * without starting it – the layout is never used in the test.
         */
        @Override
        protected PatternLayout<Object> makeNewToPatternLayout(String pattern) {
            PatternLayout<Object> pl = new PatternLayout<>();
            pl.setPattern(pattern);
            // In a real appender we would also set the context and start the layout,
            // but that is unnecessary for this unit test.
            return pl;
        }

        // The following methods are not required for the test, but they are
        // concrete implementations of the abstract methods declared in the
        // parent class (if any).  Returning null is acceptable because the test
        // never invokes them.
        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public Layout<Object> getSubjectLayout() {
            return null;
        }
    }

    @Test
    public void testGetFrom() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the 'from' field should be null.
        assertNull("Default from address should be null", appender.getFrom());

        // Set a specific from address and verify that getFrom() returns it.
        String expectedFrom = "test@example.com";
        appender.setFrom(expectedFrom);
        assertEquals("getFrom() should return the value set via setFrom()", expectedFrom, appender.getFrom());
    }
}
