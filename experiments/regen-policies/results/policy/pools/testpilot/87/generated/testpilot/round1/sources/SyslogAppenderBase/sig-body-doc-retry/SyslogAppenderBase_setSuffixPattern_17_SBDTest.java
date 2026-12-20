package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SyslogAppenderBase#setSuffixPattern(String)}.
 */
public class SyslogAppenderBase_setSuffixPattern_17_SBDTest {

    @Test
    public void testSetSuffixPattern() throws Exception {
        // Create a minimal concrete subclass of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected String buildHeader(Object eventObject) {
                return "";
            }

            @Override
            protected int getFacility(Object eventObject) {
                return 0;
            }

            @Override
            protected int getSeverity(Object eventObject) {
                return 0;
            }

            // The current Logback version defines this method as abstract.
            // Implement it so the anonymous class is concrete.
            @Override
            protected int getSeverityForEvent(Object eventObject) {
                return 0;
            }
        };

        // Verify that a non‑null pattern is stored correctly
        String pattern = "%msg%newline";
        appender.setSuffixPattern(pattern);

        Field suffixPatternField = SyslogAppenderBase.class.getDeclaredField("suffixPattern");
        suffixPatternField.setAccessible(true);
        Object storedValue = suffixPatternField.get(appender);
        assertEquals("The suffixPattern field should contain the value set via setSuffixPattern",
                     pattern, storedValue);

        // Verify that setting a null pattern results in a null field value
        appender.setSuffixPattern(null);
        Object nullValue = suffixPatternField.get(appender);
        assertNull("The suffixPattern field should be null after setting a null pattern",
                   nullValue);
    }
}
