package ch.qos.logback.core.net;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getToList_6_SBTest {

    /**
     * Minimal concrete implementation of {@link PatternLayoutBase} that simply
     * stores the pattern string. All other methods are no‑ops because they are
     * not needed for this test.
     */
    private static class DummyPatternLayout extends PatternLayoutBase<Object> {
        private String pattern;

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public String doLayout(Object event) {
            // not used in this test
            return null;
        }

        @Override
        public void setPattern(String pattern) {
            this.pattern = pattern;
        }

        @Override
        public String getPattern() {
            return pattern;
        }
    }

    @Test
    public void testGetToList() {
        // Create a concrete instance of the abstract SMTPAppenderBase.
        // All abstract factory methods are implemented to return a
        // DummyPatternLayout that simply records the supplied pattern.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for this test
            }

            @Override
            protected PatternLayoutBase<Object> makeSubjectLayout(String pattern) {
                DummyPatternLayout pl = new DummyPatternLayout();
                pl.setPattern(pattern);
                return pl;
            }

            @Override
            protected PatternLayoutBase<Object> makeNewToPatternLayout(String pattern) {
                DummyPatternLayout pl = new DummyPatternLayout();
                pl.setPattern(pattern);
                return pl;
            }

            @Override
            protected PatternLayoutBase<Object> makeNewCcPatternLayout(String pattern) {
                DummyPatternLayout pl = new DummyPatternLayout();
                pl.setPattern(pattern);
                return pl;
            }

            @Override
            protected PatternLayoutBase<Object> makeNewBccPatternLayout(String pattern) {
                DummyPatternLayout pl = new DummyPatternLayout();
                pl.setPattern(pattern);
                return pl;
            }

            @Override
            protected PatternLayoutBase<Object> makeNewFromPatternLayout(String pattern) {
                DummyPatternLayout pl = new DummyPatternLayout();
                pl.setPattern(pattern);
                return pl;
            }

            @Override
            protected PatternLayoutBase<Object> makeNewReplyToPatternLayout(String pattern) {
                DummyPatternLayout pl = new DummyPatternLayout();
                pl.setPattern(pattern);
                return pl;
            }
        };

        // Initially the list should be empty
        List<PatternLayoutBase<Object>> initialList = appender.getToList();
        assertNotNull("The returned list must never be null", initialList);
        assertTrue("Initially the to‑list should be empty", initialList.isEmpty());

        // Use the public API to set a comma‑separated list of recipients
        appender.setTo("alice@example.com, bob@example.com");

        // Retrieve the list again
        List<PatternLayoutBase<Object>> toList = appender.getToList();

        // Verify that the list now contains two PatternLayout instances
        assertEquals("There should be two entries after setting two addresses", 2, toList.size());

        // The concrete type used by our test is DummyPatternLayout
        assertTrue(toList.get(0) instanceof DummyPatternLayout);
        assertTrue(toList.get(1) instanceof DummyPatternLayout);

        // Verify that each DummyPatternLayout holds the correct pattern (the e‑mail address)
        assertEquals("alice@example.com", toList.get(0).getPattern());
        assertEquals("bob@example.com", toList.get(1).getPattern());
    }
}
