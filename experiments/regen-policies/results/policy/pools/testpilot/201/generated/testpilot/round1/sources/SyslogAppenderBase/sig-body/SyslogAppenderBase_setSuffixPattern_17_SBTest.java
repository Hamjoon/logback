package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setSuffixPattern_17_SBTest {

    @Test
    public void testSetSuffixPattern() {
        // Arrange: create a concrete instance of the abstract SyslogAppenderBase
        TestSyslogAppender appender = new TestSyslogAppender();

        // Act: set a suffix pattern
        String expectedPattern = "%msg%n";
        appender.setSuffixPattern(expectedPattern);

        // Assert: the internal suffixPattern field should reflect the value we set
        assertEquals("The suffix pattern should be stored unchanged", expectedPattern, appender.getSuffixPattern());
    }

    /**
     * Minimal concrete subclass of {@link SyslogAppenderBase} that exposes the
     * protected {@code suffixPattern} field via a public getter.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: this test does not need to actually send anything.
        }

        public String getSuffixPattern() {
            return this.suffixPattern;
        }
    }
}
