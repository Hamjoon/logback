package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link TimeBasedRollingPolicy#setTimeBasedFileNamingAndTriggeringPolicy(TimeBasedFileNamingAndTriggeringPolicy)}.
 */
public class TimeBasedRollingPolicy_setTimeBasedFileNamingAndTriggeringPolicy_4_SBTest {

    @Test
    public void testSetTimeBasedFileNamingAndTriggeringPolicy() throws Exception {
        // Arrange: create a TimeBasedRollingPolicy instance and a mock naming/triggering policy
        TimeBasedRollingPolicy<Object> rollingPolicy = new TimeBasedRollingPolicy<>();
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicy<Object> mockNamingPolicy =
                (TimeBasedFileNamingAndTriggeringPolicy<Object>) Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);

        // Act: set the mock naming/triggering policy
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockNamingPolicy);

        // Assert: the internal field must reference the mock we supplied.
        // Prefer the public getter if it exists; otherwise fall back to reflection.
        TimeBasedFileNamingAndTriggeringPolicy<Object> retrievedPolicy = null;
        try {
            // The public getter exists in recent Logback versions.
            retrievedPolicy = rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Fallback: use reflection to read the private field.
            Field field = TimeBasedRollingPolicy.class.getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            TimeBasedFileNamingAndTriggeringPolicy<Object> value =
                    (TimeBasedFileNamingAndTriggeringPolicy<Object>) field.get(rollingPolicy);
            retrievedPolicy = value;
        }

        assertSame("The policy set via setTimeBasedFileNamingAndTriggeringPolicy should be stored internally",
                mockNamingPolicy, retrievedPolicy);
    }
}
