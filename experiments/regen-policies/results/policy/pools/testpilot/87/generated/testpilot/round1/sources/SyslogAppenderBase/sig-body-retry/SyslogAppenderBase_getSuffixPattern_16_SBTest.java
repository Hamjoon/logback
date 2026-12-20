package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link SyslogAppenderBase#getSuffixPattern()}.
 *
 * The original test failed because {@link SyslogAppenderBase} is abstract and
 * requires several methods to be implemented.  This version provides a minimal
 * concrete subclass that implements all abstract members with the correct
 * visibility, allowing the test to focus solely on the suffix‑pattern behaviour.
 */
public class SyslogAppenderBase_getSuffixPattern_16_SBTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and exercise {@code getSuffixPattern()}.
     */
    private static class MinimalSyslogAppender extends SyslogAppenderBase<Object> {

        /** No‑op implementation – we are not testing the actual appending behaviour. */
        @Override
        protected void append(Object eventObject) {
            // intentionally empty
        }

        /** Required abstract method – return a dummy host. */
        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        /** Required abstract method – return a dummy port. */
        @Override
        public int getPort() {
            return 514;
        }

        /** Required abstract method – return any facility (e.g., USER). */
        @Override
        public Facility getFacility() {
            return Facility.USER;
        }

        /** Required abstract method – map an event to a syslog severity. */
        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Use INFO severity (6) as a placeholder.
            return 6;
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
