package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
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
public class TimeBasedRollingPolicy_setTimeBasedFileNamingAndTriggeringPolicy_4_STest {

    @Test
    public void testSetTimeBasedFileNamingAndTriggeringPolicy() throws Exception {
        // Arrange ------------------------------------------------------------
        // Create a TimeBasedRollingPolicy instance (raw type is sufficient for the test)
        TimeBasedRollingPolicy<Object> rollingPolicy = new TimeBasedRollingPolicy<>();

        // Mock the Context that the rolling policy expects
        Context mockContext = Mockito.mock(Context.class);
        rollingPolicy.setContext(mockContext);

        // Mock a TimeBasedFileNamingAndTriggeringPolicy
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicy<Object> mockNamingPolicy =
                (TimeBasedFileNamingAndTriggeringPolicy<Object>) Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);

        // Act ----------------------------------------------------------------
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockNamingPolicy);

        // Assert -------------------------------------------------------------
        // 1. Verify that the naming policy received the same context
        Mockito.verify(mockNamingPolicy, Mockito.times(1)).setContext(mockContext);

        // 2. Verify that the naming policy's parent was set to the rolling policy.
        //    The setParent method is declared in the super‑interface FileNamingAndTriggeringPolicy,
        //    which expects a RollingPolicy. The concrete type matches, so we can verify directly.
        Mockito.verify(mockNamingPolicy, Mockito.times(1)).setParent(rollingPolicy);

        // 3. Use reflection to ensure the private field was correctly assigned
        Field field = TimeBasedRollingPolicy.class.getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        field.setAccessible(true);
        Object fieldValue = field.get(rollingPolicy);
        assertSame("The internal naming/triggering policy should be the mock instance supplied",
                mockNamingPolicy, fieldValue);
    }
}
