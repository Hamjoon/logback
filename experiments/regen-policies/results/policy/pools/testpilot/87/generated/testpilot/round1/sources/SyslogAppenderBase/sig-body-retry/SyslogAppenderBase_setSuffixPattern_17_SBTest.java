package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setSuffixPattern_17_SBTest {

    @Test
    public void testSetSuffixPattern() throws Exception {
        // Create a minimal concrete instance of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // return a dummy severity; the actual value is irrelevant for this test
                return 0;
            }
        };

        // Verify the default value (it may be null or CoreConstants.LINE_SEPARATOR;
        // we only care that the field can be changed)
        Field suffixField = SyslogAppenderBase.class.getDeclaredField("suffixPattern");
        suffixField.setAccessible(true);
        Object defaultValue = suffixField.get(appender);

        // Set a custom suffix pattern and verify the field is updated
        String customPattern = "%msg%n";
        appender.setSuffixPattern(customPattern);
        assertEquals("Suffix pattern should be updated to the custom value",
                customPattern, suffixField.get(appender));

        // Set the suffix pattern to null and verify the field reflects the change
        appender.setSuffixPattern(null);
        assertNull("Suffix pattern should be null after setting null", suffixField.get(appender));

        // Ensure that setting the same value again does not cause unexpected side effects
        appender.setSuffixPattern(customPattern);
        assertEquals("Suffix pattern should be reset to the custom value",
                customPattern, suffixField.get(appender));

        // The default value should differ from the custom one (unless it was already null)
        if (defaultValue != null) {
            assertNotEquals("Custom pattern should differ from the original default",
                    defaultValue, suffixField.get(appender));
        }
    }
}
