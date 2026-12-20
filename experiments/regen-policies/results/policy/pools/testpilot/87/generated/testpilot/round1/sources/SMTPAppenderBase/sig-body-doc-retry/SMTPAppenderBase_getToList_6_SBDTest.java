package ch.qos.logback.core.net;

import ch.qos.logback.core.pattern.PatternLayout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getToList_6_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * exercise the protected {@code addTo(String)} method and the public
     * {@code getToList()} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the to‑list handling.
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String pattern) {
            // Use the concrete PatternLayout implementation, set the pattern and start it.
            PatternLayout<Object> layout = new PatternLayout<>();
            layout.setPattern(pattern);
            layout.start();
            return layout;
        }
    }

    @Test
    public void testGetToList() {
        // Arrange: create the appender and populate the "to" list.
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.addTo("alice@example.com");
        appender.addTo("bob@example.com");

        // Act: retrieve the list via the method under test.
        List<PatternLayoutBase<Object>> toList = appender.getToList();

        // Assert: the list is not null, has the expected size and contains the
        // patterns we added (the raw strings are stored as the pattern of each
        // PatternLayoutBase instance).
        assertNotNull("The to‑list should never be null", toList);
        assertEquals("The to‑list should contain exactly two entries", 2, toList.size());

        // Verify the patterns correspond to the values supplied to addTo().
        assertEquals("alice@example.com", toList.get(0).getPattern());
        assertEquals("bob@example.com", toList.get(1).getPattern());
    }
}
