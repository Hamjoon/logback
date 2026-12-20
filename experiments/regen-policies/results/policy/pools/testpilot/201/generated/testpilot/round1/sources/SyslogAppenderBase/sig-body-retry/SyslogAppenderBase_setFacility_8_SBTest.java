package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

public class SyslogAppenderBase_setFacility_8_SBTest {

    @Test
    public void testSetFacility() throws Exception {
        // Create a minimal concrete instance of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // Return a default severity (e.g., INFO = 6)
                return 6;
            }
        };

        // Helper to read the private/protected facilityStr field via reflection
        Field facilityField = SyslogAppenderBase.class.getDeclaredField("facilityStr");
        facilityField.setAccessible(true);

        // 1. Null input should result in a null facilityStr
        appender.setFacility(null);
        assertThat("facilityStr should be null when input is null",
                (String) facilityField.get(appender), Matchers.nullValue());

        // 2. Input with surrounding whitespace should be trimmed
        appender.setFacility("   LOCAL0   ");
        assertThat("facilityStr should be trimmed",
                (String) facilityField.get(appender), Matchers.equalTo("LOCAL0"));

        // 3. Input consisting only of whitespace should become an empty string
        appender.setFacility("   \t  ");
        assertThat("facilityStr should be empty string after trimming whitespace-only input",
                (String) facilityField.get(appender), Matchers.equalTo(""));
    }
}
