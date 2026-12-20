package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.layout.PatternLayout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getToList_6_SBDTest {

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} so that we can
     * instantiate it and test the {@code getToList()} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op for testing
        }

        /**
         * Creates a new {@link PatternLayout} for a given {@code to} address.
         */
        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String to) {
            PatternLayout<Object> layout = new PatternLayout<>();
            layout.setPattern(to);
            layout.start();
            return layout;
        }
    }

    @Test
    public void testGetToList() {
        // Arrange: create the appender and add two "to" addresses via the public API
        TestSMTPAppender appender = new TestSMTPAppender();

        appender.addTo("alice@example.com");
        appender.addTo("bob@example.com");

        // Act: retrieve the list via the public getter
        List<PatternLayoutBase<Object>> toList = appender.getToList();

        // Assert: the list reflects exactly what we added
        assertNotNull("Returned list should not be null", toList);
        assertEquals("List size should match the number of added layouts", 2, toList.size());

        assertEquals("First element should contain the first address",
                "alice@example.com", toList.get(0).getPattern());
        assertEquals("Second element should contain the second address",
                "bob@example.com", toList.get(1).getPattern());
    }
}
