package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ContextAwareBase_addInfo_7_SBTest {

    @Test
    public void testAddInfo() {
        // Arrange
        StatusManager mockStatusManager = mock(StatusManager.class);
        Context mockContext = mock(Context.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // ContextAwareBase is concrete; we can instantiate it directly.
        ContextAwareBase base = new ContextAwareBase() {};
        base.setContext(mockContext);

        String testMessage = "test info message";
        RuntimeException testException = new RuntimeException("boom");

        // Act
        base.addInfo(testMessage, testException);

        // Assert
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertThat(captured, instanceOf(InfoStatus.class));
        assertThat(captured.getMessage(), is(testMessage));
        assertThat(captured.getThrowable(), is((Throwable) testException));
        // The origin should be the ContextAwareBase instance itself
        assertThat(captured.getOrigin(), sameInstance(base));
    }
}
