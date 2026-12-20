package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContextAwareImpl_addInfo_7_STest {

    @Test
    public void testAddInfo() {
        // Arrange: mock Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Origin object that will be stored inside the ContextAwareImpl
        Object origin = new Object();

        // Create the object under test using the constructor that requires Context and origin
        ContextAwareImpl contextAware = new ContextAwareImpl(mockContext, origin);

        // Act: call addInfo with a message and a throwable
        String testMessage = "sample info message";
        RuntimeException testException = new RuntimeException("sample cause");
        contextAware.addInfo(testMessage, testException);

        // Assert: verify that a single InfoStatus was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertThat(capturedStatus, instanceOf(InfoStatus.class));
        assertThat(capturedStatus.getMessage(), is(testMessage));
        assertThat(capturedStatus.getThrowable(), sameInstance(testException));
        // The origin stored in the status should be the same object we passed to the constructor
        assertThat(capturedStatus.getOrigin(), sameInstance(origin));
    }
}
