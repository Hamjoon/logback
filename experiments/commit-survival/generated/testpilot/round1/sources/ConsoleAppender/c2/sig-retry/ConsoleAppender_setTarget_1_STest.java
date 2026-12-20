package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.ArgumentCaptor;
import static org.mockito.Mockito.*;

public class ConsoleAppender_setTarget_1_STest {

    @Test
    public void testSetTarget() {
        // ----- arrange -------------------------------------------------------
        // Mock a Context and its StatusManager so we can capture status messages.
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the appender and attach the mocked context.
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        appender.setContext(mockContext);

        // ----- act & assert : valid target ------------------------------------
        appender.setTarget("System.err");
        assertEquals("System.err", appender.getTarget());

        // No warning should have been added for a valid value.
        verify(mockStatusManager, never()).add(any(Status.class));

        // Reset interactions to isolate the next scenario.
        reset(mockStatusManager);

        // ----- act & assert : invalid target ----------------------------------
        appender.setTarget("invalidTarget");

        // In the current Logback implementation an invalid target does NOT
        // change the previously set target.  It only logs a warning.
        // Therefore we expect the target to remain "System.err".
        assertEquals("System.err", appender.getTarget());

        // Capture the status that was added.
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertTrue("Expected a WarnStatus", captured instanceof WarnStatus);
        assertThat(captured.getMessage(),
                org.hamcrest.Matchers.containsString("Unexpected target"));
    }
}
