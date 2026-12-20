package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

public class ContextAwareBase_addError_10_STest {

    @Test
    public void testAddError() {
        // Arrange: create a ContextAwareBase and mock its Context/StatusManager
        ContextAwareBase base = new ContextAwareBase();

        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        base.setContext(mockContext);

        // Act: invoke the method under test
        String testMessage = "boom";
        base.addError(testMessage);

        // Assert: verify that an ErrorStatus with the correct data was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertThat(capturedStatus, Matchers.instanceOf(ErrorStatus.class));
        assertEquals(testMessage, capturedStatus.getMessage());
        assertSame(base, capturedStatus.getOrigin());
    }
}
