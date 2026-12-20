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
 * Tests for {@link TimeBasedRollingPolicy#setTimeBasedFileNamingAndTriggeringPolicy(
 * TimeBasedFileNamingAndTriggeringPolicy)}.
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

        // Assert 1: the triggering policy should have been informed about its parent
        Mockito.verify(mockTrigger, Mockito.times(1))
               .setTimeBasedRollingPolicy(rollingPolicy);

        // Assert 2: the rolling policy must store the reference internally
        Field field = TimeBasedRollingPolicy.class.getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        field.setAccessible(true);
        Object stored = field.get(rollingPolicy);
        assertSame("The stored triggering policy should be the mock instance",
                mockTrigger, stored);
    }
}
