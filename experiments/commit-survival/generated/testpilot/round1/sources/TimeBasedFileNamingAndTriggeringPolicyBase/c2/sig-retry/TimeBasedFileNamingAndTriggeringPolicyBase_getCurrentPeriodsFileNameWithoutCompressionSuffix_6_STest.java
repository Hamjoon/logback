package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;

import java.io.File;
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

            @Override
            public boolean isTriggeringEvent(File file, Object event) {
                // Not used by the method under test.
                return false;
            }
        };

        // -----------------------------------------------------------------
        // 2. Prepare the supporting objects.
        // -----------------------------------------------------------------
        // FileNamePattern can handle the date token conversion.
        FileNamePattern fnPattern = new FileNamePattern(
                "logs/app-%d{yyyy-MM-dd}.log.gz", // pattern
                null);                           // context (not needed for this test)

        // -----------------------------------------------------------------
        // 3. Populate the (protected) fields of the base class via reflection.
        // -----------------------------------------------------------------
        // fileNamePatternStr = "logs/app-%d{yyyy-MM-dd}.log.gz"
        setField(policy, "fileNamePatternStr", "logs/app-%d{yyyy-MM-dd}.log.gz");
        // compressionMode = "gz"  (the suffix that should be stripped)
        setField(policy, "compressionMode", "gz");
        // dateInCurrentPeriod = 2021‑01‑01 00:00:00 UTC (epoch millis)
        setField(policy, "dateInCurrentPeriod", 1609459200000L);
        // fileNamePattern – the compiled pattern used for conversion
        setField(policy, "fileNamePattern", fnPattern);
        // CoreConstants.FS_DEFAULT_SEPARATOR is used internally; ensure it is set.
        setField(policy, "fileNamePattern", fnPattern); // already set, kept for clarity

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
