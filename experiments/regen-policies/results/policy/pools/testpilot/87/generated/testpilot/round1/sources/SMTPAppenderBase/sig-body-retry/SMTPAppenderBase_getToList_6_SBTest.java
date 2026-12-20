package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getToList_6_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * exercise the protected {@code addTo(String)} method and the public
     * {@code getToList()} accessor.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }

        @Override
        public void start() {
            // no‑op for testing
        }

        @Override
        public void stop() {
            // no‑op for testing
        }

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public void setLayout(Layout<Object> layout) {
            // no‑op for testing
        }

        /**
         * Create a {@link PatternLayoutBase} instance that stores the supplied
         * e‑mail address as its pattern. This satisfies the abstract contract of
         * {@link SMTPAppenderBase}.
         */
        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String to) {
            PatternLayout<Object> pl = new PatternLayout<>();
            pl.setPattern(to);
            pl.start();               // initialise the layout
            return pl;
        }
    }

    @Test
    public void testGetToList() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Initially the list should be non‑null and empty
        List<PatternLayoutBase<Object>> initialList = appender.getToList();
        assertNotNull("Initial to‑list must not be null", initialList);
        assertTrue("Initial to‑list must be empty", initialList.isEmpty());

        // Add two recipients using the protected addTo method
        appender.addTo("alice@example.com");
        appender.addTo("bob@example.com");

        // Retrieve the list and verify its contents
        List<PatternLayoutBase<Object>> toList = appender.getToList();
        assertNotNull("to‑list after adding entries must not be null", toList);
        assertEquals("to‑list should contain exactly two entries", 2, toList.size());

        // Verify that the stored patterns match the values we added
        PatternLayoutBase<Object> first = toList.get(0);
        PatternLayoutBase<Object> second = toList.get(1);
        assertEquals("First entry pattern mismatch", "alice@example.com", first.getPattern());
        assertEquals("Second entry pattern mismatch", "bob@example.com", second.getPattern());
    }
}
