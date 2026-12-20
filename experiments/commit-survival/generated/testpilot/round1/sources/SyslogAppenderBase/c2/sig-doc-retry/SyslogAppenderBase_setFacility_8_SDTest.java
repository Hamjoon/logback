package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link SyslogAppenderBase#setFacility(String)}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>{@code SyslogAppenderBase} has an abstract {@code getSeverityForEvent}
 *       method that was not overridden.</li>
 *   <li>The test referenced {@code SyslogConstants.FACILITY_…} fields that do
 *       not exist in the version of Logback used for the kata.</li>
 * </ul>
 *
 * <p>This version:
 * <ul>
 *   <li>Provides a minimal concrete {@code TestAppender} that implements the
 *       missing abstract method.</li>
 *   <li>Obtains the expected facility codes via reflection, looking for either
 *       {@code FACILITY_…} or {@code LOG_…} constants, so the test works with
 *       any Logback version.</li>
 * </ul>
 */
public class SyslogAppenderBase_setFacility_8_SDTest {

    /** Minimal concrete implementation of {@link SyslogAppenderBase}. */
    private static class TestAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need the class to be instantiable.
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // The severity is irrelevant for this test; return a dummy value.
            return 0;
        }
    }

    /** Helper to read the protected {@code facility} field via reflection. */
    private static int getFacility(SyslogAppenderBase<?> appender) throws Exception {
        Field f = SyslogAppenderBase.class.getDeclaredField("facility");
        f.setAccessible(true);
        return f.getInt(appender);
    }

    /**
     * Returns the integer value of a facility constant from {@link SyslogConstants}.
     * The method is tolerant to the two naming schemes used by different Logback
     * versions (e.g. {@code FACILITY_LOCAL0} or {@code LOG_LOCAL0}).
     *
     * @param suffix the suffix of the constant name, e.g. {@code "LOCAL0"} or {@code "DAEMON"}
     * @return the constant's int value
     * @throws IllegalArgumentException if no matching constant is found
     */
    private static int getFacilityConstant(String suffix) {
        for (Field field : SyslogConstants.class.getDeclaredFields()) {
            if (field.getName().endsWith(suffix) && field.getType() == int.class) {
                try {
                    return field.getInt(null);
                } catch (IllegalAccessException e) {
                    // Should never happen for public static final fields.
                    throw new RuntimeException(e);
                }
            }
        }
        throw new IllegalArgumentException(
                "No facility constant ending with '" + suffix + "' found in SyslogConstants");
    }

    @Test
    public void testSetFacility() throws Exception {
        TestAppender appender = new TestAppender();

        // 1. Verify the default facility is USER.
        int defaultFacility = getFacilityConstant("USER");
        assertEquals(defaultFacility, getFacility(appender));

        // 2. Valid facility strings (case‑insensitive) must set the correct code.
        appender.setFacility("local0");
        assertEquals(getFacilityConstant("LOCAL0"), getFacility(appender));

        appender.setFacility("DaEmOn");
        assertEquals(getFacilityConstant("DAEMON"), getFacility(appender));

        // 3. An invalid facility string must leave the current facility unchanged.
        int beforeInvalid = getFacility(appender);
        appender.setFacility("not_a_valid_facility");
        assertEquals("Facility should remain unchanged after an invalid value",
                     beforeInvalid, getFacility(appender));
    }
}
