package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SyslogAppenderBase#getFacility()}.
 */
public class SyslogAppenderBase_getFacility_7_SBDTest {

    @Test
    public void testGetFacility() {
        // Create a real‑method mock of the abstract SyslogAppenderBase.
        // CALLS_REAL_METHODS makes the mock invoke the actual implementation
        // of non‑abstract methods (including getFacility and setFacility)
        // while leaving abstract methods unimplemented (they are never called here).
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = Mockito.mock(SyslogAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Verify the default value is null (no facility set yet)
        assertNull("Facility should be null before it is set", appender.getFacility());

        // Set a known facility string
        String expectedFacility = "LOCAL0";
        appender.setFacility(expectedFacility);

        // The getter should now return the same string that was set
        assertEquals("Getter should return the facility that was set",
                expectedFacility, appender.getFacility());
    }
}
