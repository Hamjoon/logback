package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SyslogAppenderBase_setSuffixPattern_17_SBDTest {

    @Test
    public void testSetSuffixPattern() throws Exception {
        // Create a minimal concrete instance of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected String getPostProcessMessage(String msg) {
                // Simple pass‑through implementation; the method is abstract in the real class
                return msg;
            }

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // Return a dummy severity (e.g., LOG_INFO = 6) – the exact value is irrelevant for this test
                return 6;
            }
        };

        // Verify the initial state (should be null)
        Field suffixField = SyslogAppenderBase.class.getDeclaredField("suffixPattern");
        suffixField.setAccessible(true);
        assertNull("suffixPattern should be null before setting", suffixField.get(appender));

        // Set a new suffix pattern
        String expectedPattern = "%thread %logger - %msg%n";
        appender.setSuffixPattern(expectedPattern);

        // Verify that the internal field was updated correctly
        String actualPattern = (String) suffixField.get(appender);
        assertEquals("suffixPattern should be updated by setSuffixPattern", expectedPattern, actualPattern);
    }
}
