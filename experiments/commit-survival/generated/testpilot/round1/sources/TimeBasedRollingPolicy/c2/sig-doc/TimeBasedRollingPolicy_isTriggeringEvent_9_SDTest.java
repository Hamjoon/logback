package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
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

import java.io.File;
import java.lang.reflect.Field;

/**
 * Unit test for {@link TimeBasedRollingPolicy#isTriggeringEvent(File, Object)}.
 *
 * The test verifies that {@code TimeBasedRollingPolicy} correctly delegates the
 * call to its internal {@code TimeBasedFileNamingAndTriggeringPolicy} instance.
 */
public class TimeBasedRollingPolicy_isTriggeringEvent_9_SDTest {

    @Test
    public void testIsTriggeringEvent() throws Exception {
        // Create the policy under test
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Mock the inner TimeBasedFileNamingAndTriggeringPolicy
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy.TimeBasedFileNamingAndTriggeringPolicy<Object> mockNamingPolicy =
                (TimeBasedRollingPolicy.TimeBasedFileNamingAndTriggeringPolicy<Object>)
                        Mockito.mock(TimeBasedRollingPolicy.TimeBasedFileNamingAndTriggeringPolicy.class);

        // Stub the mock to return true for any arguments
        Mockito.when(mockNamingPolicy.isTriggeringEvent(Mockito.any(File.class), Mockito.any()))
                .thenReturn(true);

        // Inject the mock into the policy via reflection (the field is private)
        Field field = TimeBasedRollingPolicy.class.getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        field.setAccessible(true);
        field.set(policy, mockNamingPolicy);

        // Prepare dummy arguments
        File dummyFile = new File("dummy.log");
        Object dummyEvent = new Object();

        // Invoke the method under test
        boolean result = policy.isTriggeringEvent(dummyFile, dummyEvent);

        // Verify that the result matches the stubbed value
        assertTrue("The policy should return the value supplied by the naming policy", result);

        // Verify that the mock was called exactly once with the same arguments
        Mockito.verify(mockNamingPolicy, Mockito.times(1))
                .isTriggeringEvent(dummyFile, dummyEvent);
    }
}
