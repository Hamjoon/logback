package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.util.Date;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link TimeBasedFileNamingAndTriggeringPolicyBase#getElapsedPeriodsFileName()}.
 *
 * <p>The original test failed because the abstract methods of
 * {@code TimeBasedFileNamingAndTriggeringPolicyBase} have a different signature
 * (they require a {@code File} argument) and the class does not expose a public
 * {@code setFileNamePattern(String)} method.  The fix creates a concrete
 * subclass that implements the correct abstract methods, sets the required
 * {@code FileNamePattern} via reflection, and injects a custom
 * {@link RollingCalendar} that returns deterministic dates.</p>
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_getElapsedPeriodsFileName_5_STest {

    @Test
    public void testGetElapsedPeriodsFileName() throws Exception {
        // -----------------------------------------------------------------
        // 1. Minimal concrete implementation of the abstract class.
        // -----------------------------------------------------------------
        class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {
            @Override
            public void start() {
                // no‑op
            }

            @Override
            public boolean isTriggeringEvent(File file, Object event) {
                return false;
            }

            @Override
            public String getCurrentPeriodsFileName() {
                return null;
            }

            @Override
            public void rollover() {
                // no‑op
            }
        }

        TestPolicy policy = new TestPolicy();

        // -----------------------------------------------------------------
        // 2. Provide a Logback Context (required for FileNamePattern).
        // -----------------------------------------------------------------
        Context context = new ContextBase();
        policy.setContext(context);

        // -----------------------------------------------------------------
        // 3. Initialise the file‑name pattern via reflection (the base class
        //    does not expose a public setter for a String pattern).
        // -----------------------------------------------------------------
        FileNamePattern fnPattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log", context);
        Field fnPatternField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("fileNamePattern");
        fnPatternField.setAccessible(true);
        fnPatternField.set(policy, fnPattern);

        // -----------------------------------------------------------------
        // 4. Mock the RollingCalendar – we use a simple anonymous subclass
        //    instead of Mockito to avoid visibility issues.
        // -----------------------------------------------------------------
        final Date currentDate = new Date(1577923200000L);   // 2020‑01‑02 00:00:00 UTC
        final Date previousDate = new Date(1577836800000L); // 2020‑01‑01 00:00:00 UTC

        RollingCalendar rc = new RollingCalendar(policy) {
            @Override
            public Date getCurrentPeriodDate() {
                return currentDate;
            }

            @Override
            public Date getPreviousPeriodDate(Date date) {
                // the argument is ignored – we always return the fixed previous date
                return previousDate;
            }
        };

        // -----------------------------------------------------------------
        // 5. Replace the internally created RollingCalendar with our stub.
        // -----------------------------------------------------------------
        Field rcField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("rc");
        rcField.setAccessible(true);
        rcField.set(policy, rc);

        // -----------------------------------------------------------------
        // 6. Execute the method under test and verify the result.
        // -----------------------------------------------------------------
        String elapsedFileName = policy.getElapsedPeriodsFileName();

        assertEquals("test-2020-01-01.log", elapsedFileName);
    }
}
