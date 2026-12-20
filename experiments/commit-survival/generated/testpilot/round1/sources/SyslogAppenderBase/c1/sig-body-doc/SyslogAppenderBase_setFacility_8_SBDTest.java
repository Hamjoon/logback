package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link SyslogAppenderBase#setFacility(String)}.
 */
public class SyslogAppenderBase_setFacility_8_SBDTest {

    @Test
    public void testSetFacility() throws Exception {
        // Create a mock that calls real methods (so the real setFacility logic is executed)
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = (SyslogAppenderBase<Object>) Mockito.mock(
                SyslogAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // ---- Test trimming and normal assignment ----
        appender.setFacility("  USER  ");
        Field facilityField = SyslogAppenderBase.class.getDeclaredField("facilityStr");
        facilityField.setAccessible(true);
        String storedValue = (String) facilityField.get(appender);
        assertEquals("USER", storedValue);

        // ---- Test null handling (should store null) ----
        appender.setFacility(null);
        storedValue = (String) facilityField.get(appender);
        assertNull(storedValue);
    }
}
