package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;

import static org.junit.Assert.assertTrue;

/**
 * Tests the {@link TimeBasedRollingPolicy#isTriggeringEvent(File, Object)} method.
 * The test replaces the internal {@code timeBasedFileNamingAndTriggeringPolicy}
 * with a Mockito mock to verify that the call is delegated correctly.
 */
public class TimeBasedRollingPolicy_isTriggeringEvent_9_SDTest {

    @Test
    public void testIsTriggeringEvent() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create and start a real TimeBasedRollingPolicy instance.
        // -----------------------------------------------------------------
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase());
        // a simple pattern – the actual pattern does not matter for this test
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        policy.start();

        // -----------------------------------------------------------------
        // 2. Mock the internal TimeBasedFileNamingAndTriggeringPolicy.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy.TimeBasedFileNamingAndTriggeringPolicy<Object> mockTrigger =
                (TimeBasedRollingPolicy.TimeBasedFileNamingAndTriggeringPolicy<Object>)
                        Mockito.mock(TimeBasedRollingPolicy.TimeBasedFileNamingAndTriggeringPolicy.class);

        // make the mock return true for any arguments
        Mockito.when(mockTrigger.isTriggeringEvent(Mockito.any(File.class), Mockito.any()))
                .thenReturn(true);

        // -----------------------------------------------------------------
        // 3. Inject the mock into the policy via reflection.
        // -----------------------------------------------------------------
        Field triggerField = TimeBasedRollingPolicy.class
                .getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        triggerField.setAccessible(true);
        triggerField.set(policy, mockTrigger);

        // -----------------------------------------------------------------
        // 4. Call the method under test and verify the result.
        // -----------------------------------------------------------------
        File activeFile = new File("dummy.log");
        boolean result = policy.isTriggeringEvent(activeFile, new Object());

        assertTrue("The delegating policy should return the mock's value (true).", result);
        Mockito.verify(mockTrigger).isTriggeringEvent(activeFile, Mockito.any());

        // -----------------------------------------------------------------
        // 5. Clean up.
        // -----------------------------------------------------------------
        policy.stop();
    }
}
