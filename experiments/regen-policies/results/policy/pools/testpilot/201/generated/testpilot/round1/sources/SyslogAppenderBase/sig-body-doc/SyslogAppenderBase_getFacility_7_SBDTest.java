package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link SyslogAppenderBase#getFacility()}.
 *
 * The test creates a real‑method mock of the abstract {@code SyslogAppenderBase}
 * class, sets a known facility string using {@code setFacility(String)} and
 * verifies that {@code getFacility()} returns exactly the value that was set.
 *
 * Only one {@code @Test} method is provided as required.
 */
public class SyslogAppenderBase_getFacility_7_SBDTest {

    @Test
    public void testGetFacility() {
        // Create a mock that calls real methods for the concrete parts of the class.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = Mockito.mock(SyslogAppenderBase.class,
                                                          Mockito.CALLS_REAL_METHODS);

        // The SyslogAppenderBase validates the facility string; "LOCAL0" is a standard
        // syslog facility and therefore accepted.
        String expectedFacility = "LOCAL0";
        appender.setFacility(expectedFacility);

        // Verify that getFacility returns the value that was set.
        assertEquals("The facility returned by getFacility() should match the value set via setFacility().",
                     expectedFacility,
                     appender.getFacility());
    }
}
