package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import org.mockito.Mockito;

import java.text.SimpleDateFormat;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_setCurrentTime_8_STest {

    /**
     * A minimal concrete subclass that exposes the protected state so that we can
     * verify the effect of {@code setCurrentTime(long)}.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {
        TestPolicy() {
            // initialise a mock Context (required by ContextAwareBase)
            Context mockContext = Mockito.mock(Context.class);
            setContext(mockContext);

            // configure a RollingCalendar – the pattern is irrelevant for this test,
            // we only need it to be non‑null so that setCurrentTime can call rc.setCurrentTime(...)
            rc = new RollingCalendar();
            rc.setContext(mockContext);
            rc.setDatePattern("yyyy-MM-dd");
            rc.start();

            // configure a DateTokenConverter that will produce a date string from the timestamp
            dtc = new DateTokenConverter();
            dtc.setContext(mockContext);
            dtc.setPattern("yyyy-MM-dd");
            dtc.start();
        }

        // expose the protected fields for assertions
        String getElapsedPeriodsFileName() {
            return elapsedPeriodsFileName;
        }

        long getCurrentTime() {
            return currentTime;
        }
    }

    @Test
    public void testSetCurrentTime() {
        // Force a deterministic timezone for the test
        TimeZone originalTZ = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // 2021‑01‑01 00:00:00 UTC in milliseconds
            long fixedTime = 1609459200000L;

            TestPolicy policy = new TestPolicy();

            // invoke the method under test
            policy.setCurrentTime(fixedTime);

            // verify that the internal currentTime field was updated
            assertEquals("currentTime should be set to the supplied value", fixedTime, policy.getCurrentTime());

            // verify that the elapsedPeriodsFileName reflects the formatted date
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
            String expectedFileName = sdf.format(fixedTime);
            assertEquals("elapsedPeriodsFileName should be the formatted date", expectedFileName,
                    policy.getElapsedPeriodsFileName());

            // also verify that the RollingCalendar received the same timestamp
            // RollingCalendar exposes its current time via getCurrentTime()
            assertEquals("RollingCalendar should have the same current time",
                    fixedTime, policy.rc.getCurrentTime());
        } finally {
            // restore original timezone
            TimeZone.setDefault(originalTZ);
        }
    }
}
