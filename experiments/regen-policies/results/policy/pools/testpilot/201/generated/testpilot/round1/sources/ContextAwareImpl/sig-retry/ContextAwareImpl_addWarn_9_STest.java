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

public class ContextAwareImpl_addWarn_9_STest {

    @Test
    public void testAddWarn() {
        // Arrange: create mocks for Context and StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // The origin object that ContextAwareImpl will use
        Object origin = new Object();

        // Create the ContextAwareImpl under test using the required constructor
        ContextAwareImpl ca = new ContextAwareImpl(mockContext, origin);

        // Act: invoke addWarn with a message and an exception
        String testMessage = "something went wrong";
        RuntimeException testException = new RuntimeException("boom");
        ca.addWarn(testMessage, testException);

        // Assert: verify that a WarnStatus was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertThat(captured, instanceOf(WarnStatus.class));
        assertThat(captured.getMessage(), is(testMessage));
        assertThat(captured.getThrowable(), is((Throwable) testException));
        // The origin of the status should be the object we passed to the constructor
        assertThat(captured.getOrigin(), sameInstance(origin));
    }
}
