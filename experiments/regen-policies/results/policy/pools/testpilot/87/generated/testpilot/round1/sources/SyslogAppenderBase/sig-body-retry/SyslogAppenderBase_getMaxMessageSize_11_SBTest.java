package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Tests for {@link SyslogAppenderBase#getMaxMessageSize()}.
 */
public class SyslogAppenderBase_getMaxMessageSize_11_SBTest {

    /**
     * Verifies that {@code getMaxMessageSize()} returns the value stored in the
     * {@code maxMessageSize} field. The test first checks the default value
     * (which must be a positive integer) and then changes the field via reflection
     * to a custom value and asserts that the getter reflects the change.
     */
    @Test
    public void testGetMaxMessageSize() throws Exception {
        // Create a concrete instance of the abstract SyslogAppenderBase.
        TestSyslogAppender appender = new TestSyslogAppender();

        // 1. Verify the default value is a positive integer.
        int defaultSize = appender.getMaxMessageSize();
        assertThat("Default maxMessageSize should be > 0", defaultSize, Matchers.greaterThan(0));

        // 2. Change the private field 'maxMessageSize' via reflection.
        Field maxMessageSizeField = SyslogAppenderBase.class.getDeclaredField("maxMessageSize");
        maxMessageSizeField.setAccessible(true);
        int newSize = 4096;
        maxMessageSizeField.set(appender, newSize);

        // 3. Verify that the getter now returns the new value.
        assertEquals("Getter should return the value set via reflection", newSize, appender.getMaxMessageSize());
    }

    /**
     * Minimal concrete subclass of {@link SyslogAppenderBase} required for instantiation.
     * The generic type parameter is {@code Object} because the test does not depend on
     * any specific logging event type.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing.
        }

        @Override
        public void start() {
            // No‑op for testing.
        }

        @Override
        public void stop() {
            // No‑op for testing.
        }

        // -----------------------------------------------------------------
        // Implement the abstract methods required by SyslogAppenderBase.
        // -----------------------------------------------------------------

        /**
         * Returns a dummy severity for the supplied event. The actual value is
         * irrelevant for this test; we simply return the INFO severity (6).
         */
        @Override
        protected int getSeverityForEvent(Object eventObject) {
            return 6; // INFO severity as defined by Syslog.
        }

        /**
         * Returns a dummy facility. The concrete value is not used by the test,
         * so we return the standard USER facility.
         */
        @Override
        protected String getFacility() {
            return "USER";
        }
    }
}
