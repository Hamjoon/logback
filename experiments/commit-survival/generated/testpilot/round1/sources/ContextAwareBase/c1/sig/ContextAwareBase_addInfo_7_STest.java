package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;

public class ContextAwareBase_addInfo_7_STest {

    @Test
    public void testAddInfo() {
        // Arrange: create a ContextAwareBase and mock its Context/StatusManager
        ContextAwareBase base = new ContextAwareBase();

        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        base.setContext(mockContext);

        RuntimeException ex = new RuntimeException("cause");

        // Act: invoke the method under test
        base.addInfo("test message", ex);

        // Assert: a single InfoStatus with the correct data was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertThat(captured, instanceOf(InfoStatus.class));
        assertEquals("test message", captured.getMessage());
        assertSame(base, captured.getOrigin());
        assertSame(ex, ((InfoStatus) captured).getThrowable());
    }
}
