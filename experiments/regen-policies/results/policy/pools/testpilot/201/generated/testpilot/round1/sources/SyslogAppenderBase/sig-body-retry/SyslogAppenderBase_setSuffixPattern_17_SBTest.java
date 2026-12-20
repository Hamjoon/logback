package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link SyslogAppenderBase#setSuffixPattern(String)}.
 */
public class SyslogAppenderBase_setSuffixPattern_17_SBTest {

    @Test
    public void testSetSuffixPattern() {
        // Arrange: create a concrete instance of the abstract SyslogAppenderBase
        TestSyslogAppender appender = new TestSyslogAppender();

        // Act: set a suffix pattern
        String expectedPattern = "%msg%n";
        appender.setSuffixPattern(expectedPattern);

        // Assert: the internal suffixPattern field should reflect the value we set
        assertEquals("The suffix pattern should be stored unchanged",
                     expectedPattern, appender.getSuffixPattern());
    }

    /**
     * Minimal concrete subclass of {@link SyslogAppenderBase} that
     *  - implements the required abstract method {@code getSeverityForEvent},
     *  - exposes the protected {@code suffixPattern} field via a public getter.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: this test does not need to actually send anything.
        }

        /**
         * The abstract method required by {@link SyslogAppenderBase}.
         * For the purpose of this test we can return any valid severity.
         * Here we return {@code 6} which corresponds to INFO level in syslog.
         */
        @Override
        protected int getSeverityForEvent(Object eventObject) {
            return 6; // INFO severity
        }

        /**
         * Exposes the protected {@code suffixPattern} field for verification.
         */
        public String getSuffixPattern() {
            return this.suffixPattern;
        }
    }
}
