package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Date;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_getElapsedPeriodsFileName_5_STest {

    /**
     * Verify that {@code getElapsedPeriodsFileName()} returns the file name that corresponds to the
     * *previous* rolling period as defined by the {@link RollingCalendar}. The test creates a concrete
     * subclass of the abstract {@link TimeBasedFileNamingAndTriggeringPolicyBase}, injects a mocked
     * {@link RollingCalendar} that returns a known current date and a known previous date, and then
     * checks that the generated file name matches the expected pattern.
     */
    @Test
    public void testGetElapsedPeriodsFileName() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a minimal concrete implementation of the abstract class.
        // -----------------------------------------------------------------
        class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {
            @Override
            public void start() { /* no‑op */ }

            @Override
            public boolean isTriggeringEvent(Object event) { return false; }

            @Override
            public String getCurrentPeriodsFileName() { return null; }

            @Override
            public void rollover() { /* no‑op */ }
        }

        TestPolicy policy = new TestPolicy();

        // -----------------------------------------------------------------
        // 2. Configure the file name pattern.  The pattern contains a date token
        //    that will be replaced by the date supplied by the mocked RollingCalendar.
        // -----------------------------------------------------------------
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");

        // -----------------------------------------------------------------
        // 3. Mock RollingCalendar to control the dates returned.
        //    - current period date  : 2020‑01‑02
        //    - previous period date : 2020‑01‑01
        // -----------------------------------------------------------------
        RollingCalendar rcMock = Mockito.mock(RollingCalendar.class);
        Date currentDate = new Date(1577923200000L);   // 2020‑01‑02 00:00:00 UTC
        Date previousDate = new Date(1577836800000L); // 2020‑01‑01 00:00:00 UTC

        Mockito.when(rcMock.getCurrentPeriodDate()).thenReturn(currentDate);
        Mockito.when(rcMock.getPreviousPeriodDate(currentDate)).thenReturn(previousDate);

        // -----------------------------------------------------------------
        // 4. Replace the internally created RollingCalendar with our mock.
        // -----------------------------------------------------------------
        Field rcField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("rc");
        rcField.setAccessible(true);
        rcField.set(policy, rcMock);

        // -----------------------------------------------------------------
        // 5. Invoke the method under test and verify the result.
        // -----------------------------------------------------------------
        String elapsedFileName = policy.getElapsedPeriodsFileName();

        assertEquals("test-2020-01-01.log", elapsedFileName);
    }
}
