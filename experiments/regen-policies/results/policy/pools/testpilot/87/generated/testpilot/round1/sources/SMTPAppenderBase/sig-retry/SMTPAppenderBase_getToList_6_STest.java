package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getToList_6_STest {

    /**
     * Minimal concrete subclass of the abstract {@link SMTPAppenderBase}.
     * It provides the required abstract implementations and a public
     * {@code setTo} delegating to the (protected) setter in the base class.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public Layout<Object> getSubjectLayout() {
            return null;
        }

        /**
         * The base class defines {@code setTo(String)} as {@code protected},
         * therefore we expose a public wrapper so the test can configure it.
         */
        @Override
        public void setTo(String to) {
            super.setTo(to);
        }

        /**
         * The base class requires a concrete {@link PatternLayoutBase}
         * implementation for the optional “to” pattern.  For the purpose of
         * this test a very small implementation that simply stores the
         * pattern string is sufficient.
         */
        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String pattern) {
            return new SimplePatternLayout(pattern);
        }

        /**
         * Simple {@link PatternLayoutBase} implementation that only stores the
         * pattern string.  The {@code doLayout} method is never used in this
         * test, so it returns {@code null}.
         */
        private static class SimplePatternLayout extends PatternLayoutBase<Object> {
            SimplePatternLayout(String pattern) {
                setPattern(pattern);
            }

            @Override
            public void start() {
                // No‑op – we do not need any real start‑up logic for the test.
            }

            @Override
            public String doLayout(Object event) {
                return null;
            }
        }
    }

    @Test
    public void testGetToList() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Set a comma‑separated list with irregular spacing
        appender.setTo("alice@example.com,  bob@example.com ,carol@example.com");

        // First call – should parse and cache the list
        List<PatternLayoutBase<Object>> firstCall = appender.getToList();
        assertNotNull(firstCall);
        assertEquals(3, firstCall.size());

        // Verify that each stored pattern layout contains the trimmed address
        assertEquals("alice@example.com", firstCall.get(0).getPattern());
        assertEquals("bob@example.com",   firstCall.get(1).getPattern());
        assertEquals("carol@example.com", firstCall.get(2).getPattern());

        // Second call – should return the same cached list instance
        List<PatternLayoutBase<Object>> secondCall = appender.getToList();
        assertSame(firstCall, secondCall);
    }
}
