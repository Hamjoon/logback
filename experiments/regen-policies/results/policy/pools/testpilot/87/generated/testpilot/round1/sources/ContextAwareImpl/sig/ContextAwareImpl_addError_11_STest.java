package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class ContextAwareImpl_addError_11_STest {

    @Test
    public void testAddError() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the object under test and inject the mocked context
        ContextAwareImpl impl = new ContextAwareImpl();
        impl.setContext(mockContext);

        // The throwable we will pass
        RuntimeException cause = new RuntimeException("boom");

        // Act: invoke the method under test
        impl.addError("something went wrong", cause);

        // Assert: capture the Status that was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertThat(captured, instanceOf(ErrorStatus.class));
        assertThat(captured.getMessage(), is("something went wrong"));
        assertThat(captured.getOrigin(), sameInstance(impl));

        // The captured status should be an ErrorStatus that holds the original throwable
        ErrorStatus errorStatus = (ErrorStatus) captured;
        assertThat(errorStatus.getThrowable(), sameInstance(cause));
    }
}
