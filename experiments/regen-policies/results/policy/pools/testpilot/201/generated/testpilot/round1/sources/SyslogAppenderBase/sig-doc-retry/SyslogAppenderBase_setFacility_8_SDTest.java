package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SyslogAppenderBase_setFacility_8_SDTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and exercise the {@code setFacility} logic.
     */
    private static class TestAppender extends SyslogAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need the setter logic.
        }

        /**
         * {@link SyslogAppenderBase} requires subclasses to provide a severity for
         * each event.  For the purpose of this test the exact value is irrelevant,
         * so we simply return the INFO severity (value 6 as defined by RFC 5424).
         */
        @Override
        protected int getSeverityForEvent(Object eventObject) {
            return 6; // INFO
        }
    }

    /**
     * Helper that obtains a facility constant from {@link SyslogConstants}.
     * The constant name may be either {@code FACILITY_<NAME>} (older Logback
     * versions) or just {@code <NAME>} (newer versions).  This method hides the
     * version‑specific details from the test logic.
     */
    private static int facilityConstant(String name) {
        try {
            // first try the historic "FACILITY_…" naming
            Field f = SyslogConstants.class.getField("FACILITY_" + name);
            return f.getInt(null);
        } catch (NoSuchFieldException e) {
            // fall back to the newer simple name (e.g. "USER")
            try {
                Field f = SyslogConstants.class.getField(name);
                return f.getInt(null);
            } catch (Exception ex) {
                throw new IllegalStateException(
                        "Unable to locate facility constant for name: " + name, ex);
            }
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Unable to read facility constant for name: " + name, e);
        }
    }

    @Test
    public void testSetFacility() {
        TestAppender appender = new TestAppender();

        // default facility should be USER as defined by SyslogAppenderBase
        assertEquals(facilityConstant("USER"), appender.getFacility());

        // valid facility, upper‑case – should be mapped correctly
        appender.setFacility("LOCAL4");
        assertEquals(facilityConstant("LOCAL4"), appender.getFacility());

        // valid facility, lower‑case – case‑insensitive handling
        appender.setFacility("local7");
        assertEquals(facilityConstant("LOCAL7"), appender.getFacility());

        // another valid facility, mixed case
        appender.setFacility("DaEmOn");
        assertEquals(facilityConstant("DAEMON"), appender.getFacility());

        // invalid facility – the internal facility value must remain unchanged
        int beforeInvalid = appender.getFacility();
        appender.setFacility("INVALID_FACILITY_NAME");
        assertEquals("Facility should stay unchanged after an invalid value",
                beforeInvalid, appender.getFacility());
    }
}
