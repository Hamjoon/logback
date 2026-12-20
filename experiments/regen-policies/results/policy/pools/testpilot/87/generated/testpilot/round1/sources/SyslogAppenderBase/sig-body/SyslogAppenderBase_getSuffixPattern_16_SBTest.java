package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getSuffixPattern_16_SBTest {

    /**
     * A minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and exercise {@code getSuffixPattern()}.
     */
    private static class MinimalSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        protected String getRemoteHost() {
            // Return a dummy host – the value is irrelevant for this test.
            return "localhost";
        }

        @Override
        protected int getPort() {
            // Return a dummy port – the value is irrelevant for this test.
            return 514;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are not testing the actual appending behaviour.
        }
    }

    @Test
    public void testGetSuffixPattern() {
        MinimalSyslogAppender appender = new MinimalSyslogAppender();

        // By default the suffix pattern should be null (no explicit configuration).
        assertNull("Default suffixPattern should be null", appender.getSuffixPattern());

        // Set a custom suffix pattern and verify that the getter returns the same value.
        String expectedPattern = "%msg%n";
        appender.setSuffixPattern(expectedPattern);
        assertEquals("Getter should return the pattern set via setter",
                expectedPattern, appender.getSuffixPattern());

        // Change the pattern again to ensure the getter reflects the latest value.
        String anotherPattern = "<%thread> %msg";
        appender.setSuffixPattern(anotherPattern);
        assertEquals("Getter should reflect the most recent pattern",
                anotherPattern, appender.getSuffixPattern());
    }
}
