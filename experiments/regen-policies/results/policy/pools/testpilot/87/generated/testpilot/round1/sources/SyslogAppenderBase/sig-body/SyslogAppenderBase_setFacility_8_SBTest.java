package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link SyslogAppenderBase#setFacility(String)}.
 */
public class SyslogAppenderBase_setFacility_8_SBTest {

    @Test
    public void testSetFacility() throws Exception {
        // Create a real‑method mock of the abstract class so we can invoke the concrete method.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = (SyslogAppenderBase<Object>) Mockito.mock(
                SyslogAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Helper to read the private/protected field "facilityStr".
        Field facilityField = SyslogAppenderBase.class.getDeclaredField("facilityStr");
        facilityField.setAccessible(true);

        // 1. Null input → field stays null.
        appender.setFacility(null);
        assertNull("facilityStr should be null when null is passed", facilityField.get(appender));

        // 2. Input with surrounding whitespace → should be trimmed.
        appender.setFacility("  LOCAL0  ");
        assertThat("facilityStr should be trimmed",
                (String) facilityField.get(appender),
                Matchers.equalTo("LOCAL0"));

        // 3. Normal input without extra whitespace → should be stored unchanged.
        appender.setFacility("LOCAL1");
        assertThat("facilityStr should match the supplied string",
                (String) facilityField.get(appender),
                Matchers.equalTo("LOCAL1"));
    }
}
