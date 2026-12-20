package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link SyslogAppenderBase#setSuffixPattern(String)}.
 */
public class SyslogAppenderBase_setSuffixPattern_17_SBTest {

    @Test
    public void testSetSuffixPattern() throws Exception {
        // Create a mock of the abstract class that calls real methods.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Define a suffix pattern and set it.
        String expectedPattern = "%d{HH:mm:ss} %msg%n";
        appender.setSuffixPattern(expectedPattern);

        // Use reflection to read the private field 'suffixPattern'.
        Field suffixField = SyslogAppenderBase.class.getDeclaredField("suffixPattern");
        suffixField.setAccessible(true);
        Object actualValue = suffixField.get(appender);

        // Verify that the field was correctly updated.
        assertEquals("The suffixPattern field should contain the value passed to setSuffixPattern",
                     expectedPattern, actualValue);
    }
}
