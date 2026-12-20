package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;

public class ContextAwareBase_addError_10_SBTest {

    @Test
    public void testAddError() {
        // Arrange: create a ContextAwareBase instance and mock its Context/StatusManager
        ContextAwareBase base = new ContextAwareBase() {};
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        base.setContext(mockContext);

        // Act: invoke the method under test
        String errorMessage = "Something went wrong";
        base.addError(errorMessage);

        // Assert: verify that an ErrorStatus with the correct message and origin was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertThat(capturedStatus, instanceOf(ErrorStatus.class));
        assertEquals(errorMessage, capturedStatus.getMessage());
        assertSame(base, capturedStatus.getOrigin());
    }
}
