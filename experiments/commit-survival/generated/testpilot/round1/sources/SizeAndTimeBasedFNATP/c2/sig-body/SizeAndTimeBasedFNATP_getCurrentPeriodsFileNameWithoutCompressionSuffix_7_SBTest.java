package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Date;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link SizeAndTimeBasedFNATP#getCurrentPeriodsFileNameWithoutCompressionSuffix()}.
 */
public class SizeAndTimeBasedFNATP_getCurrentPeriodsFileNameWithoutCompressionSuffix_7_SBTest {

    @Test
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffix() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a TimeBasedRollingPolicy with a known file name pattern.
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();
        TimeBasedRollingPolicy<Object> tbrp = new TimeBasedRollingPolicy<>();
        tbrp.setContext(context);
        // pattern includes a date (%d) and an index (%i) and a compression suffix (.gz)
        tbrp.setFileNamePattern("test-%d{yyyy-MM-dd}.%i.gz");
        // start() will initialise the internal FileNamePattern objects,
        // including the one without the compression suffix.
        tbrp.start();

        // -----------------------------------------------------------------
        // 2. Create the SizeAndTimeBasedFNATP and wire it to the policy.
        // -----------------------------------------------------------------
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
        fnatp.setTimeBasedRollingPolicy(tbrp);

        // -----------------------------------------------------------------
        // 3. Inject the date and the period counter that the method will use.
        // -----------------------------------------------------------------
        Date epoch = new Date(0L); // 1970‑01‑01
        // dateInCurrentPeriod
        Field dateField = SizeAndTimeBasedFNATP.class.getDeclaredField("dateInCurrentPeriod");
        dateField.setAccessible(true);
        dateField.set(fnatp, epoch);
        // currentPeriodsCounter
        Field counterField = SizeAndTimeBasedFNATP.class.getDeclaredField("currentPeriodsCounter");
        counterField.setAccessible(true);
        counterField.setLong(fnatp, 5L);

        // -----------------------------------------------------------------
        // 4. Invoke the method under test and verify the result.
        // -----------------------------------------------------------------
        String actual = fnatp.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        // Expected: pattern without ".gz", date formatted, and the counter appended.
        String expected = "test-1970-01-01.5";
        assertEquals("The generated file name does not match the expected pattern",
                expected, actual);
    }
}
