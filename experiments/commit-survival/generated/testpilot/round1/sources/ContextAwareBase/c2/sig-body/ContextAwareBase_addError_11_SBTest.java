package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ContextAwareBase_addError_11_SBTest {

    // Simple concrete subclass of ContextAwareBase to be able to instantiate it.
    private static class TestContextAware extends ContextAwareBase {
        // No extra behaviour needed.
    }

    @Test
    public void testAddError() {
        // Arrange
        TestContextAware aware = new TestContextAware();

        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        aware.setContext(mockContext);

        String testMessage = "Something went wrong";
        RuntimeException testException = new RuntimeException("Root cause");

        // Act
        aware.addError(testMessage, testException);

        // Assert
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).addStatus(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertThat(captured, instanceOf(ErrorStatus.class));
        assertThat(captured.getMessage(), is(testMessage));
        assertThat(captured.getOrigin(), is(aware.getClass().getName()));
        // The throwable is stored only in ErrorStatus, so we need to cast.
        assertThat(((ErrorStatus) captured).getThrowable(), sameInstance(testException));
    }
}
