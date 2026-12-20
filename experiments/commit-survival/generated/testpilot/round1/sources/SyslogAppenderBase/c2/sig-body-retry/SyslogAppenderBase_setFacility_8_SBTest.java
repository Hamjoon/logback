package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Tests for {@link SyslogAppenderBase#setFacility(String)}.
 */
public class SyslogAppenderBase_setFacility_8_SBTest {

    /**
     * Verifies that {@code setFacility(String)} trims the supplied string,
     * stores {@code null} unchanged, and correctly assigns the trimmed value
     * to the internal {@code facilityStr} field.
     */
    @Test
    public void testSetFacility() throws Exception {
        // Create a minimal concrete subclass of the abstract SyslogAppenderBase.
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // no‑op severity for testing
                return 0;
            }

            @Override
            public String getRemoteHost() {
                return null;
            }

            @Override
            public int getPort() {
                return 0;
            }

            @Override
            public void start() {
                // no‑op for testing
            }

            @Override
            public void stop() {
                // no‑op for testing
            }
        };

        // Helper to read the (protected) facilityStr field via reflection.
        Field facilityStrField = SyslogAppenderBase.class.getDeclaredField("facilityStr");
        facilityStrField.setAccessible(true);

        // 1. Null input should leave facilityStr as null.
        appender.setFacility(null);
        assertNull("facilityStr should be null when input is null", facilityStrField.get(appender));

        // 2. Input with surrounding whitespace should be trimmed.
        appender.setFacility("  LOCAL0  ");
        assertThat("facilityStr should be trimmed",
                (String) facilityStrField.get(appender), Matchers.equalTo("LOCAL0"));

        // 3. Normal input without extra whitespace should be stored unchanged.
        appender.setFacility("KERN");
        assertThat("facilityStr should match the supplied string",
                (String) facilityStrField.get(appender), Matchers.equalTo("KERN"));
    }
}
