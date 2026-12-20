package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getFacility_7_SDTest {

    @Test
    public void testGetFacility() {
        // Create a minimal concrete subclass of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }

            @Override
            protected String getSeverityForEvent(Object eventObject) {
                // Not needed for this test – return a dummy value
                return null;
            }
        };

        // By default the facility should be "USER" (as defined in SyslogAppenderBase)
        assertEquals("USER", appender.getFacility());

        // Change the facility to a different valid value and verify the getter reflects it
        appender.setFacility("LOCAL0");
        assertEquals("LOCAL0", appender.getFacility());

        // Setting the facility to null should result in a null return from the getter
        appender.setFacility(null);
        assertNull(appender.getFacility());
    }
}
