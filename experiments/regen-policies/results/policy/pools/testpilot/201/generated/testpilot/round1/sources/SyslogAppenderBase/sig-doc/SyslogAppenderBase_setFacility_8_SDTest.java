package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.SyslogAppenderBase;
import ch.qos.logback.core.net.SyslogConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setFacility_8_SDTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and inspect the protected {@code facility} field.
     */
    private static class TestAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need the setter logic.
        }

        int getFacility() {
            return this.facility;
        }
    }

    @Test
    public void testSetFacility() {
        TestAppender appender = new TestAppender();

        // default facility should be USER as defined by SyslogAppenderBase
        assertEquals(SyslogConstants.FACILITY_USER, appender.getFacility());

        // valid facility, upper‑case – should be mapped correctly
        appender.setFacility("LOCAL4");
        assertEquals(SyslogConstants.FACILITY_LOCAL4, appender.getFacility());

        // valid facility, lower‑case – case‑insensitive handling
        appender.setFacility("local7");
        assertEquals(SyslogConstants.FACILITY_LOCAL7, appender.getFacility());

        // another valid facility, mixed case
        appender.setFacility("DaEmOn");
        assertEquals(SyslogConstants.FACILITY_DAEMON, appender.getFacility());

        // invalid facility – the internal facility value must remain unchanged
        int beforeInvalid = appender.getFacility();
        appender.setFacility("INVALID_FACILITY_NAME");
        assertEquals("Facility should stay unchanged after an invalid value",
                beforeInvalid, appender.getFacility());
    }
}
