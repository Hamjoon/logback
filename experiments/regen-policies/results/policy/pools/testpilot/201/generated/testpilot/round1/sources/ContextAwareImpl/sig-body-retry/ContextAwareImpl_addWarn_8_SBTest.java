package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ContextAwareImpl_addWarn_8_SBTest {

    @Test
    public void testAddWarn() {
        // Arrange: create a mock Context and StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Use a distinct origin object so we can verify it later
        Object origin = new Object();

        // ContextAwareImpl requires a Context and an origin in its constructor
        ContextAwareImpl contextAware = new ContextAwareImpl(mockContext, origin);
        // The context is already set via the constructor, but calling setContext again is harmless
        contextAware.setContext(mockContext);

        // Act: invoke the method under test
        String warningMessage = "test warning";
        contextAware.addWarn(warningMessage);

        // Assert: capture the Status passed to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        // It must be a WarnStatus
        assertThat(capturedStatus, instanceOf(WarnStatus.class));
        // Message must match
        assertEquals(warningMessage, capturedStatus.getMessage());
        // Origin must be the one supplied to the ContextAwareImpl constructor
        assertSame(origin, capturedStatus.getOrigin());
    }
}
