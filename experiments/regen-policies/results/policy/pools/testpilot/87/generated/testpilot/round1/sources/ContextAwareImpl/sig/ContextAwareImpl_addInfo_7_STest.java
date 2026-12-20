package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ContextAwareImpl_addInfo_7_STest {

    @Test
    public void testAddInfo() {
        // Arrange
        ContextAwareImpl ca = new ContextAwareImpl();

        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        ca.setContext(mockContext); // this also wires the mockStatusManager inside ca

        String testMessage = "test info message";
        RuntimeException testException = new RuntimeException("test cause");

        // Act
        ca.addInfo(testMessage, testException);

        // Assert
        // Capture the Status that was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertThat(capturedStatus, instanceOf(InfoStatus.class));
        assertThat(capturedStatus.getMessage(), is(testMessage));
        assertThat(capturedStatus.getThrowable(), sameInstance(testException));
        // The origin of the status should be the ContextAwareImpl instance itself
        assertThat(capturedStatus.getOrigin(), sameInstance(ca));
    }
}
