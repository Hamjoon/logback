package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.*;

public class ContextAwareBase_addInfo_7_STest {

    @Test
    public void testAddInfo() {
        // Arrange: create a ContextAwareBase and mock its Context and StatusManager
        ContextAwareBase base = new ContextAwareBase();
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        base.setContext(mockContext);

        RuntimeException exception = new RuntimeException("cause");

        // Act: invoke addInfo with a message and a throwable
        base.addInfo("test message", exception);

        // Assert: verify that an InfoStatus was added to the StatusManager with correct details
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertThat(capturedStatus, instanceOf(InfoStatus.class));

        InfoStatus infoStatus = (InfoStatus) capturedStatus;
        assertEquals("test message", infoStatus.getMessage());
        assertSame(exception, infoStatus.getThrowable());
        assertSame(base, infoStatus.getOrigin());
    }
}
