package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link SMTPAppenderBase#getToAsListOfString()}.
 */
public class SMTPAppenderBase_getToAsListOfString_30_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and invoke the concrete {@code getToAsListOfString()} method.
     */
    private static class TestAppender extends SMTPAppenderBase<Object> {

        /** No‑op implementation – not needed for these tests. */
        @Override
        protected void append(Object eventObject) {
            // intentionally empty
        }

        /** No‑op start – required by the parent class. */
        @Override
        public void start() {
            // intentionally empty
        }

        /** No‑op stop – required by the parent class. */
        @Override
        public void stop() {
            // intentionally empty
        }

        /** Expose a public setter for the {@code to} field (the original setter is
         *  package‑private/protected in some Logback versions). */
        public void setTo(String to) {
            this.to = to;
        }
    }

    @Test
    public void testGetToAsListOfString() {
        TestAppender appender = new TestAppender();

        // 1. Normal comma‑separated list with surrounding whitespace.
        appender.setTo("alice@example.com,  bob@example.com ,carol@example.com");
        List<String> result = appender.getToAsListOfString();
        assertEquals("Expected three parsed addresses", 3, result.size());
        assertEquals("alice@example.com", result.get(0));
        assertEquals("bob@example.com", result.get(1));
        assertEquals("carol@example.com", result.get(2));

        // 2. Empty string should yield an empty list.
        appender.setTo("");
        result = appender.getToAsListOfString();
        assertTrue("Empty 'to' should produce an empty list", result.isEmpty());

        // 3. Null value should also yield an empty list.
        appender.setTo(null);
        result = appender.getToAsListOfString();
        assertTrue("Null 'to' should produce an empty list", result.isEmpty());

        // 4. List containing empty entries (e.g., consecutive commas) should ignore them.
        appender.setTo("dave@example.com,,  ,eve@example.com");
        result = appender.getToAsListOfString();
        assertEquals("Expected two valid addresses", 2, result.size());
        assertEquals("dave@example.com", result.get(0));
        assertEquals("eve@example.com", result.get(1));
    }
}
