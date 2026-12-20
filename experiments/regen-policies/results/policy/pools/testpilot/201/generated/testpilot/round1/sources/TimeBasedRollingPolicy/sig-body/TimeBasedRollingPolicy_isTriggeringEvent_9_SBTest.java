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

/**
 * Tests the delegation performed by {@link TimeBasedRollingPolicy#isTriggeringEvent(File, Object)}.
 * The method should simply forward the call to the configured
 * {@link TimeBasedFileNamingAndTriggeringPolicy} and return its result.
 */
public class TimeBasedRollingPolicy_isTriggeringEvent_9_SBTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testIsTriggeringEvent() {
        // Arrange ------------------------------------------------------------
        // Create a TimeBasedRollingPolicy instance with a generic type of Object.
        TimeBasedRollingPolicy<Object> rollingPolicy = new TimeBasedRollingPolicy<>();

        // Mock the internal TimeBasedFileNamingAndTriggeringPolicy.
        TimeBasedFileNamingAndTriggeringPolicy<Object> mockPolicy =
                (TimeBasedFileNamingAndTriggeringPolicy<Object>) Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);

        // Inject the mock into the rolling policy.
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockPolicy);

        // Prepare a dummy active file and two distinct events.
        File activeFile = new File("dummy.log");
        Object eventTrue = new Object();
        Object eventFalse = new Object();

        // Stub the mock to return true for the first event and false for the second.
        Mockito.when(mockPolicy.isTriggeringEvent(activeFile, eventTrue)).thenReturn(true);
        Mockito.when(mockPolicy.isTriggeringEvent(activeFile, eventFalse)).thenReturn(false);

        // Act ----------------------------------------------------------------
        boolean resultTrue = rollingPolicy.isTriggeringEvent(activeFile, eventTrue);
        boolean resultFalse = rollingPolicy.isTriggeringEvent(activeFile, eventFalse);

        // Assert -------------------------------------------------------------
        assertTrue("The rolling policy should return true when the delegate returns true.", resultTrue);
        assertFalse("The rolling policy should return false when the delegate returns false.", resultFalse);

        // Verify that the delegate was called with the exact arguments.
        Mockito.verify(mockPolicy).isTriggeringEvent(activeFile, eventTrue);
        Mockito.verify(mockPolicy).isTriggeringEvent(activeFile, eventFalse);
        Mockito.verifyNoMoreInteractions(mockPolicy);
    }
}
