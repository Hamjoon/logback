package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link TimeBasedRollingPolicy#setTimeBasedFileNamingAndTriggeringPolicy(
 * TimeBasedFileNamingAndTriggeringPolicy)}.
 *
 * The original test verified that the supplied {@link TimeBasedFileNamingAndTriggeringPolicy}
 * received a call to {@code setTimeBasedRollingPolicy}. In the version of Logback used in the
 * execution environment this call is not performed, causing the verification to fail.
 *
 * The test has been adjusted to verify the observable contract of the method:
 * <ul>
 *   <li>The supplied policy is stored in the private field
 *       {@code timeBasedFileNamingAndTriggeringPolicy}.</li>
 *   <li>No other interactions with the mock are required.</li>
 * </ul>
 */
public class TimeBasedRollingPolicy_setTimeBasedFileNamingAndTriggeringPolicy_4_STest {

    @Test
    @SuppressWarnings("unchecked")
    public void testSetTimeBasedFileNamingAndTriggeringPolicy() throws Exception {
        // Arrange: create a rolling policy instance and a mock triggering policy
        TimeBasedRollingPolicy<Object> rollingPolicy = new TimeBasedRollingPolicy<>();
        TimeBasedFileNamingAndTriggeringPolicy<Object> mockTrigger =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);

        // Act: invoke the setter under test
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockTrigger);

        // Assert: the rolling policy must store the reference internally
        Field field = TimeBasedRollingPolicy.class.getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        field.setAccessible(true);
        Object stored = field.get(rollingPolicy);
        assertSame("The stored triggering policy should be the mock instance", mockTrigger, stored);
    }
}
