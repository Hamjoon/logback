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

public class ContextAwareBase_addWarn_9_STest {

    // Simple concrete subclass so we can instantiate ContextAwareBase
    private static class TestAware extends ContextAwareBase {
        TestAware() {
            // No explicit name handling – the default implementation is sufficient for the test
        }
    }

    @Test
    public void testAddWarn() {
        // Arrange
        TestAware aware = new TestAware();
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);

        // Make the Context return our mocked StatusManager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        aware.setContext(mockContext);

        String warningMessage = "Something went wrong";
        RuntimeException cause = new RuntimeException("Root cause");

        // Act
        aware.addWarn(warningMessage, cause);

        // Assert
        // Capture the status that was added to the manager
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(captor.capture());

        Status captured = captor.getValue();
        assertThat(captured, instanceOf(WarnStatus.class));
        assertThat(captured.getMessage(), is(warningMessage));
        assertThat(captured.getThrowable(), sameInstance(cause));
        // The origin of the status should be the ContextAwareBase instance
        assertThat(captured.getOrigin(), sameInstance(aware));
    }
}
