package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setFacility_8_SDTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and inspect the protected {@code facility} field.
     */
    private static class TestAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for the purpose of this test.
        }
    }

    private static int getFacility(SyslogAppenderBase<?> appender) throws Exception {
        Field f = SyslogAppenderBase.class.getDeclaredField("facility");
        f.setAccessible(true);
        return f.getInt(appender);
    }

    @Test
    public void testSetFacility() throws Exception {
        TestAppender appender = new TestAppender();

        // 1. Verify the default facility is USER.
        assertEquals(SyslogConstants.FACILITY_USER, getFacility(appender));

        // 2. Valid facility strings (case‑insensitive) must set the correct code.
        appender.setFacility("local0");
        assertEquals(SyslogConstants.FACILITY_LOCAL0, getFacility(appender));

        appender.setFacility("DaEmOn");
        assertEquals(SyslogConstants.FACILITY_DAEMON, getFacility(appender));

        // 3. An invalid facility string must leave the current facility unchanged.
        int beforeInvalid = getFacility(appender);
        appender.setFacility("not_a_valid_facility");
        assertEquals("Facility should remain unchanged after an invalid value",
                     beforeInvalid, getFacility(appender));
    }
}
