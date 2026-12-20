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
import static org.hamcrest.Matchers.instanceOf;

public class ContextAwareBase_addWarn_8_STest {

    @Test
    public void testAddWarn() {
        // Arrange: create a ContextAwareBase instance and mock its Context/StatusManager
        ContextAwareBase base = new ContextAwareBase() {};
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        base.setContext(mockContext);

        // Act: invoke the method under test
        String warningMessage = "test warning";
        base.addWarn(warningMessage);

        // Assert: a WarnStatus with the correct message and origin was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertThat(capturedStatus, instanceOf(WarnStatus.class));
        assertEquals(warningMessage, capturedStatus.getMessage());
        assertSame(base, capturedStatus.getOrigin());
    }
}
