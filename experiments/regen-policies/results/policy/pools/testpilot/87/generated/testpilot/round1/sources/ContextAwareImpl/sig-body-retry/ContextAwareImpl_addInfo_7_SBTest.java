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
        // Arrange
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // ContextAwareImpl does not have a no‑arg constructor; it requires a Context and an origin object.
        // We pass the mocked Context and a simple origin (the test instance itself).
        ContextAwareImpl contextAware = new ContextAwareImpl(mockContext, this);

        String testMessage = "sample info message";
        RuntimeException testException = new RuntimeException("sample cause");

        // Act
        contextAware.addInfo(testMessage, testException);

        // Assert
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertThat(capturedStatus, instanceOf(InfoStatus.class));
        assertThat(capturedStatus.getMessage(), is(testMessage));
        assertThat(capturedStatus.getOrigin(), is((Object) contextAware));
        assertThat(capturedStatus.getThrowable(), is((Throwable) testException));
    }
}
