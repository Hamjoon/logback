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
import static org.hamcrest.Matchers.*;

public class ContextAwareBase_addWarn_9_SBTest {

    // Simple concrete subclass of ContextAwareBase to expose protected behavior
    private static class TestAware extends ContextAwareBase {
        // no additional behavior needed
    }

    @Test
    public void testAddWarn() {
        // Arrange
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        TestAware aware = new TestAware();
        aware.setContext(mockContext);

        String warningMessage = "Something went wrong";
        RuntimeException cause = new RuntimeException("Root cause");

        // Act
        aware.addWarn(warningMessage, cause);

        // Assert
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertThat(captured, instanceOf(WarnStatus.class));
        assertEquals(warningMessage, captured.getMessage());
        assertEquals(cause, captured.getThrowable());
        // The origin should be the concrete subclass name (TestAware)
        assertEquals(aware.getDeclaredOrigin(), captured.getOrigin());
    }
}
