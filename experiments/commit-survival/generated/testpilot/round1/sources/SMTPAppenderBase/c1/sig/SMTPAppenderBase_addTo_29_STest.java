package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.Arrays;

/**
 * Tests for {@link SMTPAppenderBase#addTo(String)}.
 */
public class SMTPAppenderBase_addTo_29_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and inspect the protected {@code to} list.
     */
    private static class TestAppender extends SMTPAppenderBase<Object> {
        // expose the protected list for assertions
        public List<String> getToList() {
            return to;
        }

        // The abstract methods required by SMTPAppenderBase – they are not used
        // in this test, so we return {@code null}.
        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public EventEvaluator<Object> getEvaluator() {
            return null;
        }

        @Override
        public String getSubject() {
            return null;
        }

        // No‑op implementations of the lifecycle methods.
        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }
    }

    @Test
    public void testAddTo() {
        TestAppender appender = new TestAppender();

        // 1. Adding a null value should leave the list empty.
        appender.addTo(null);
        assertTrue("Recipient list should be empty after adding null", appender.getToList().isEmpty());

        // 2. Add a complex string with commas, spaces and empty entries.
        String recipients = "alice@example.com, bob@example.com , ,carol@example.com  ,   ";
        appender.addTo(recipients);

        // Expected addresses after parsing and trimming, empty entries ignored.
        List<String> expected = Arrays.asList(
                "alice@example.com",
                "bob@example.com",
                "carol@example.com"
        );

        assertEquals("Recipient list size should match expected", expected.size(), appender.getToList().size());
        assertEquals("Recipient list contents should match expected order", expected, appender.getToList());
    }
}
