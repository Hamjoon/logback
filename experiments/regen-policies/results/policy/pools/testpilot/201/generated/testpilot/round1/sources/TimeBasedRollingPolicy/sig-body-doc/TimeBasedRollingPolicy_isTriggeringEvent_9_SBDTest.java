package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Tests that {@link TimeBasedRollingPolicy#isTriggeringEvent(File, Object)} correctly
 * delegates to its {@code TimeBasedFileNamingAndTriggeringPolicy} implementation.
 */
public class TimeBasedRollingPolicy_isTriggeringEvent_9_SBDTest {

    @Test
    public void testIsTriggeringEvent() throws Exception {
        // Arrange ------------------------------------------------------------
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicy<Object> mockNamingPolicy =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);

        TimeBasedRollingPolicy<Object> rollingPolicy = new TimeBasedRollingPolicy<>();

        // inject the mock into the private field of TimeBasedRollingPolicy
        Field field = TimeBasedRollingPolicy.class.getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        field.setAccessible(true);
        field.set(rollingPolicy, mockNamingPolicy);

        File activeFile = new File("dummy.log");
        Object eventTrue = new Object();
        Object eventFalse = new Object();

        // stub the mock: true for the first event, false for the second
        Mockito.when(mockNamingPolicy.isTriggeringEvent(eq(activeFile), eq(eventTrue))).thenReturn(true);
        Mockito.when(mockNamingPolicy.isTriggeringEvent(eq(activeFile), eq(eventFalse))).thenReturn(false);

        // Act ----------------------------------------------------------------
        boolean resultTrue = rollingPolicy.isTriggeringEvent(activeFile, eventTrue);
        boolean resultFalse = rollingPolicy.isTriggeringEvent(activeFile, eventFalse);

        // Assert -------------------------------------------------------------
        assertTrue("Expected true when underlying policy returns true", resultTrue);
        assertFalse("Expected false when underlying policy returns false", resultFalse);

        // Verify that the delegate was called with the exact arguments
        Mockito.verify(mockNamingPolicy).isTriggeringEvent(eq(activeFile), eq(eventTrue));
        Mockito.verify(mockNamingPolicy).isTriggeringEvent(eq(activeFile), eq(eventFalse));
        Mockito.verifyNoMoreInteractions(mockNamingPolicy);
    }
}
