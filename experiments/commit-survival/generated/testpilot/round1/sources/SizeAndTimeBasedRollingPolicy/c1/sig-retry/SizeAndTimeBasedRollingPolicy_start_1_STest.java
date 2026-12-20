package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SizeAndTimeBasedRollingPolicy_start_1_STest {

    @Test
    public void testStart() {
        // Arrange ------------------------------------------------------------
        // Mock the Logback context
        Context mockContext = mock(Context.class);

        // Create the rolling policy instance and configure the mandatory properties
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        policy.setContext(mockContext);
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.%i.log");
        FileSize maxSize = FileSize.valueOf("10MB");
        policy.setMaxFileSize(maxSize);

        // Mock the triggering policy that the rolling policy delegates to
        @SuppressWarnings("unchecked")
        SizeAndTimeBasedFNATP<Object> mockTrigger = mock(SizeAndTimeBasedFNATP.class);
        policy.setTimeBasedFileNamingAndTriggeringPolicy(mockTrigger);

        // Mock a parent FileAppender – the rolling policy expects a non‑null parent
        @SuppressWarnings("unchecked")
        FileAppender<Object> mockParent = mock(FileAppender.class);
        // The rolling policy only calls rawFileProperty() on the parent during start().
        // Returning any non‑null value (or null) is sufficient for the test – we just avoid NPE.
        when(mockParent.rawFileProperty()).thenReturn(null);
        policy.setParent(mockParent);

        // Act ----------------------------------------------------------------
        policy.start();

        // Assert -------------------------------------------------------------
        assertTrue("Policy should be started", policy.isStarted());

        // Verify that the rolling policy correctly configured the trigger
        verify(mockTrigger, times(1)).setMaxFileSize(eq(maxSize));
        verify(mockTrigger, times(1)).start();
    }
}
