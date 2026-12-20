package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContextAwareImpl_addWarn_8_STest {

    @Test
    public void testAddWarn() {
        // Arrange: create a ContextAwareImpl and mock its Context and StatusManager
        ContextAwareImpl contextAware = new ContextAwareImpl();
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        contextAware.setContext(mockContext);

        // Act: invoke addWarn with a test message
        String testMessage = "test warning message";
        contextAware.addWarn(testMessage);

        // Assert: verify that a WarnStatus was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertThat(capturedStatus, instanceOf(WarnStatus.class));
        assertThat(capturedStatus.getMessage(), is(testMessage));
        // The origin of the status should be the ContextAwareImpl instance itself
        assertThat(capturedStatus.getOrigin(), sameInstance(contextAware));
    }
}
