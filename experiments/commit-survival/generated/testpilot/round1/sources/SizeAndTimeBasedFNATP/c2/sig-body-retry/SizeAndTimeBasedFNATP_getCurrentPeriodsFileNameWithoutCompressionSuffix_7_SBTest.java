package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.SizeAndTimeBasedFNATP;
import ch.qos.logback.core.rolling.helper.TimeBasedRollingPolicy;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.RollingFileAppender;
import org.junit.Test;

import java.io.File;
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
        // 1. Prepare a RollingFileAppender and a TimeBasedRollingPolicy with a known
        //    file name pattern.
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();

        // a temporary file – we never actually write to it, we only need a valid path
        File temp = File.createTempFile("logback-test", ".log");
        temp.deleteOnExit();

        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setFile(temp.getAbsolutePath());

        TimeBasedRollingPolicy<Object> tbrp = new TimeBasedRollingPolicy<>();
        tbrp.setContext(context);
        // pattern includes a date (%d) and an index (%i) and a compression suffix (.gz)
        tbrp.setFileNamePattern("test-%d{yyyy-MM-dd}.%i.gz");
        // the policy must know its parent appender
        tbrp.setParent(appender);
        tbrp.start();

        // now wire the appender to the policy (required for a fully initialised state)
        appender.setRollingPolicy(tbrp);
        appender.start();

        // -----------------------------------------------------------------
        // 2. Create the SizeAndTimeBasedFNATP and wire it to the policy and appender.
        // -----------------------------------------------------------------
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
        fnatp.setContext(context);
        fnatp.setParent(appender);                 // avoid NPE on parent.rawFileProperty()
        fnatp.setTimeBasedRollingPolicy(tbrp);
        fnatp.start();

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
