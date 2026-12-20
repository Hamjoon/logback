package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getToAsListOfString_30_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} that
     * supplies the abstract {@code makeNewToPatternLayout} method and
     * exposes a public {@code setTo} method (the original setter is
     * protected in Logback).
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op – we only need the base functionality for the test
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            // a very simple PatternLayout – sufficient for the abstract contract
            PatternLayout pl = new PatternLayout();
            pl.setPattern(pattern);
            pl.setContext(getContext());
            pl.start();
            return pl;
        }

        /** expose the protected {@code setTo} method for the test */
        public void setTo(String to) {
            super.setTo(to);
        }
    }

    /**
     * Verify that {@link SMTPAppenderBase#getToAsListOfString()} correctly parses the
     * {@code to} property into a list of trimmed e‑mail addresses.
     *
     * <p>The test covers:
     * <ul>
     *   <li>null {@code to} → empty list</li>
     *   <li>empty string → empty list</li>
     *   <li>single address → list with one element</li>
     *   <li>multiple addresses with commas and surrounding whitespace → list with all trimmed entries</li>
     * </ul>
     */
    @Test
    public void testGetToAsListOfString() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // 1. null "to" → empty list
        appender.setTo(null);
        List<String> result = appender.getToAsListOfString();
        assertNotNull("Result should never be null", result);
        assertTrue("Result should be empty when 'to' is null", result.isEmpty());

        // 2. empty string → empty list
        appender.setTo("");
        result = appender.getToAsListOfString();
        assertTrue("Result should be empty when 'to' is empty", result.isEmpty());

        // 3. single address
        appender.setTo("single@example.com");
        result = appender.getToAsListOfString();
        assertEquals("Exactly one address expected", 1, result.size());
        assertEquals("single@example.com", result.get(0));

        // 4. multiple addresses with commas and whitespace
        appender.setTo("first@example.com,  second@example.com ,third@example.com ,  fourth@example.com");
        result = appender.getToAsListOfString();
        assertEquals("Four addresses expected", 4, result.size());
        assertEquals("first@example.com", result.get(0));
        assertEquals("second@example.com", result.get(1));
        assertEquals("third@example.com", result.get(2));
        assertEquals("fourth@example.com", result.get(3));
    }
}
