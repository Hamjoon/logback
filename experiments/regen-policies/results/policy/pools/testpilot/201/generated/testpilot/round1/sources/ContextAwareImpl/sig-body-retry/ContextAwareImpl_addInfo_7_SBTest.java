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

public class ContextAwareImpl_addInfo_7_SBTest {

    @Test
    public void testAddInfo() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Origin object that will be stored in the generated Status
        Object origin = new Object();

        // Instance under test – use the constructor that requires a Context and an origin
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, origin);

        // The message and throwable we will pass
        String testMessage = "sample info message";
        RuntimeException testException = new RuntimeException("sample cause");

        // Act: invoke the method under test
        impl.addInfo(testMessage, testException);

        // Assert: capture the Status that was added to the manager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();

        // The status must be an InfoStatus
        assertThat(capturedStatus, instanceOf(InfoStatus.class));

        // Verify its contents
        assertEquals(testMessage, capturedStatus.getMessage());
        assertEquals(testException, capturedStatus.getThrowable());

        // The origin stored in the status should be the origin object we supplied
        assertSame(origin, capturedStatus.getOrigin());
    }
}
