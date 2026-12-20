package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.Instant;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_setDateInCurrentPeriod_7_SBTest {

    @Test
    public void testSetDateInCurrentPeriod() throws Exception {
        // Arrange: create a concrete instance of a subclass (TimeBasedRollingPolicy)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Use reflection to obtain the protected method
        Method setDateMethod = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredMethod("setDateInCurrentPeriod", long.class);
        setDateMethod.setAccessible(true);

        // Choose a deterministic timestamp
        long timestamp = 1_640_995_200_000L; // 2022-01-01T00:00:00Z

        // Act: invoke the protected method
        setDateMethod.invoke(policy, timestamp);

        // Use reflection to read the private field dateInCurrentPeriod
        Field dateField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("dateInCurrentPeriod");
        dateField.setAccessible(true);
        Object instantObj = dateField.get(policy);

        // Assert: the field is set to the expected Instant
        assertNotNull("dateInCurrentPeriod should not be null after setting", instantObj);
        assertTrue("dateInCurrentPeriod should be an Instant", instantObj instanceof Instant);
        Instant actualInstant = (Instant) instantObj;
        Instant expectedInstant = Instant.ofEpochMilli(timestamp);
        assertEquals("dateInCurrentPeriod does not match the supplied timestamp",
                expectedInstant, actualInstant);
    }
}
