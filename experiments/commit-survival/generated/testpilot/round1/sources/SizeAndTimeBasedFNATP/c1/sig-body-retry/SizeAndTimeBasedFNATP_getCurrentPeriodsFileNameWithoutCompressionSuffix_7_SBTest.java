package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Test for {@link SizeAndTimeBasedFNATP#getCurrentPeriodsFileNameWithoutCompressionSuffix()}.
 */
public class SizeAndTimeBasedFNATP_getCurrentPeriodsFileNameWithoutCompressionSuffix_7_SBTest {

    @Test
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffix() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a TimeBasedRollingPolicy with a known file name pattern.
        // -----------------------------------------------------------------
        TimeBasedRollingPolicy<Object> tbrp = new TimeBasedRollingPolicy<>();
        tbrp.setContext(new ContextBase());
        // pattern without compression suffix – %d for date, %i for index
        tbrp.setFileNamePattern("log-%d{yyyy-MM-dd}.%i");
        tbrp.start(); // initializes fileNamePatternWithoutCompSuffix

        // -----------------------------------------------------------------
        // 2. Create a dummy parent appender (required by the policy).
        // -----------------------------------------------------------------
        FileAppender<Object> dummyAppender = new FileAppender<>();
        dummyAppender.setContext(new ContextBase());
        dummyAppender.setFile("target/dummy.log"); // any writable location
        dummyAppender.start();

        // -----------------------------------------------------------------
        // 3. Create the SizeAndTimeBasedFNATP instance and inject the policy
        //    and the dummy parent.
        // -----------------------------------------------------------------
        SizeAndTimeBasedFNATP<Object> fnATP = new SizeAndTimeBasedFNATP<>();
        // set the rolling policy
        Field tbrpField = SizeAndTimeBasedFNATP.class.getDeclaredField("tbrp");
        tbrpField.setAccessible(true);
        tbrpField.set(fnATP, tbrp);
        // set the parent appender (public API)
        fnATP.setParent(dummyAppender);

        // -----------------------------------------------------------------
        // 4. Set the internal period date (epoch) and a counter value.
        // -----------------------------------------------------------------
        // dateInCurrentPeriod is defined in TimeBasedFileNamingAndTriggeringPolicyBase
        Field dateField = SizeAndTimeBasedFNATP.class.getSuperclass()
                .getDeclaredField("dateInCurrentPeriod");
        dateField.setAccessible(true);
        // epoch (1970‑01‑01) – this will be formatted by the pattern above.
        dateField.setLong(fnATP, 0L);

        // currentPeriodsCounter is also defined in the same superclass.
        Field counterField = SizeAndTimeBasedFNATP.class.getSuperclass()
                .getDeclaredField("currentPeriodsCounter");
        counterField.setAccessible(true);
        counterField.setInt(fnATP, 5); // arbitrary counter value

        // -----------------------------------------------------------------
        // 5. Invoke the method under test and verify the result.
        // -----------------------------------------------------------------
        String result = fnATP.getCurrentPeriodsFileNameWithoutCompressionSuffix();

        // Expected: "log-1970-01-01.5"
        assertEquals("log-1970-01-01.5", result);
    }
}
