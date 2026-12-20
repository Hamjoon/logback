package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.ArgumentCaptor;
import static org.mockito.Mockito.*;

public class ContextAwareBase_addWarn_9_SBTest {

    @Test
    public void testAddWarn() {
        // Arrange: create a concrete instance of ContextAwareBase
        ContextAwareBase base = new ContextAwareBase() {};

        // Mock Context and StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        base.setContext(mockContext);

        // Test data
        String msg = "warn message";
        Throwable throwable = new RuntimeException("test exception");

        // Act: invoke the method under test
        base.addWarn(msg, throwable);

        // Assert: verify that a WarnStatus was added with correct details
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be a WarnStatus", capturedStatus instanceof WarnStatus);
        WarnStatus warnStatus = (WarnStatus) capturedStatus;

        assertEquals("Message should match", msg, warnStatus.getMessage());
        assertEquals("Throwable should match", throwable, warnStatus.getThrowable());
        assertSame("Origin should be the ContextAwareBase instance", base, warnStatus.getOrigin());
    }
}
