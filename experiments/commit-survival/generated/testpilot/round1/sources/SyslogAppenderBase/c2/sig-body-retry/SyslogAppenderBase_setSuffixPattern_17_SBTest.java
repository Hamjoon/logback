package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setSuffixPattern_17_SBTest {

    /**
     * Minimal concrete implementation of the abstract {@link SyslogAppenderBase}
     * so that we can instantiate it in the test.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        protected String buildHeader(Object event) {
            // No header needed for this test.
            return "";
        }

        @Override
        protected int getSeverityForEvent(Object event) {
            // Return a dummy severity value; the actual value is irrelevant for this test.
            return 0;
        }
    }

    @Test
    public void testSetSuffixPattern() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // Verify the default suffix pattern (as defined in SyslogAppenderBase).
        assertEquals(CoreConstants.LINE_SEPARATOR, appender.getSuffixPattern());

        // Change the suffix pattern and verify the change is reflected.
        String newPattern = "MyCustomSuffix";
        appender.setSuffixPattern(newPattern);
        assertEquals(newPattern, appender.getSuffixPattern());

        // Setting a null suffix pattern should result in a null value.
        appender.setSuffixPattern(null);
        assertNull(appender.getSuffixPattern());
    }
}
