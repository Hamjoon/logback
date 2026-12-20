package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link TimeBasedFileNamingAndTriggeringPolicyBase#getCurrentPeriodsFileNameWithoutCompressionSuffix()}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_getCurrentPeriodsFileNameWithoutCompressionSuffix_6_STest {

    /**
     * Verify that the method correctly substitutes the date token and strips the compression suffix
     * (e.g. ".gz") from the generated file name.
     */
    @Test
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffix() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a minimal concrete subclass of the abstract base class.
        // -----------------------------------------------------------------
        TimeBasedFileNamingAndTriggeringPolicyBase policy = new TimeBasedFileNamingAndTriggeringPolicyBase() {
            // The abstract methods are not needed for this test; we provide dummy
            // implementations to satisfy the compiler.
            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }

            @Override
            public boolean isStarted() {
                return true;
            }

            @Override
            public String getCurrentPeriodsFileName() {
                // Not used by the method under test.
                return null;
            }
        };

        // -----------------------------------------------------------------
        // 2. Prepare the supporting objects (RollingCalendar & DateTokenConverter)
        // -----------------------------------------------------------------
        RollingCalendar rc = new RollingCalendar(TimeZone.getTimeZone("UTC"));
        DateTokenConverter dtc = new DateTokenConverter("%d{yyyy-MM-dd}", rc);

        // -----------------------------------------------------------------
        // 3. Populate the (protected) fields of the base class via reflection.
        // -----------------------------------------------------------------
        // fileNamePatternStr = "logs/app-%d{yyyy-MM-dd}.log.gz"
        setField(policy, "fileNamePatternStr", "logs/app-%d{yyyy-MM-dd}.log.gz");
        // compressionMode = "gz"  (the suffix that should be stripped)
        setField(policy, "compressionMode", "gz");
        // dateInCurrentPeriod = 2021‑01‑01 00:00:00 UTC (epoch millis)
        setField(policy, "dateInCurrentPeriod", 1609459200000L);
        // rc and dtc are required for date conversion
        setField(policy, "rc", rc);
        setField(policy, "dtc", dtc);
        // CoreConstants.FS_DEFAULT_SEPARATOR is used internally; ensure it is set.
        setField(policy, "fileNamePattern", "logs/app-%d{yyyy-MM-dd}.log.gz");

        // -----------------------------------------------------------------
        // 4. Invoke the method under test.
        // -----------------------------------------------------------------
        String result = policy.getCurrentPeriodsFileNameWithoutCompressionSuffix();

        // -----------------------------------------------------------------
        // 5. Verify the result.
        // -----------------------------------------------------------------
        // Expected: "logs/app-2021-01-01.log"
        String expected = "logs/app-2021-01-01.log";
        assertEquals("The generated file name should contain the formatted date and omit the compression suffix",
                expected, result);
    }

    /**
     * Utility to set a (possibly protected) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = null;
        Class<?> cls = target.getClass();
        // Walk the class hierarchy until the field is found.
        while (cls != null) {
            try {
                f = cls.getDeclaredField(fieldName);
                break;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        if (f == null) {
            throw new IllegalArgumentException("Field '" + fieldName + "' not found in class hierarchy.");
        }
        f.setAccessible(true);
        f.set(target, value);
    }
}
