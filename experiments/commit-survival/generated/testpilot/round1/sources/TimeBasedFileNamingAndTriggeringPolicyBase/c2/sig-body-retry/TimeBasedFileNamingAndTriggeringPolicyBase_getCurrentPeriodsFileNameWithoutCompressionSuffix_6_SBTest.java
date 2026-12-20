package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import org.junit.Test;

import java.io.File;
import java.time.Instant;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_getCurrentPeriodsFileNameWithoutCompressionSuffix_6_SBTest {

    @Test
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffix() {
        // Create a minimal concrete instance of the abstract base class.
        // Only the abstract methods required by the hierarchy are implemented.
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy =
                new TimeBasedFileNamingAndTriggeringPolicyBase<Object>() {
                    @Override public void start() {}
                    @Override public void stop() {}
                    @Override public boolean isStarted() { return true; }

                    // TriggeringPolicy<E> requires this method.
                    @Override public boolean isTriggeringEvent(File file, Object event) {
                        return false;
                    }
                };

        // Configure the file‑name pattern (without compression suffix).
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        converter.setPattern("log-%d{yyyy-MM-dd}.txt");
        policy.fileNamePatternWithoutCompSuffix = converter;

        // Set a known instant (the epoch) so that the expected output is deterministic.
        policy.dateInCurrentPeriod = Instant.ofEpochSecond(0L); // 1970‑01‑01 00:00:00 UTC

        // Invoke the method under test.
        String actual = policy.getCurrentPeriodsFileNameWithoutCompressionSuffix();

        // Verify that the pattern was applied correctly.
        assertEquals("log-1970-01-01.txt", actual);
    }
}
