package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ContextAwareBase_addWarn_8_SBTest {

    @Test
    public void testAddWarn() {
        // Arrange: create a ContextAwareBase instance (anonymous subclass) and mock collaborators
        ContextAwareBase subject = new ContextAwareBase() { };
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);

        // Context should return the mocked StatusManager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Attach the mock context to the subject
        subject.setContext(mockContext);

        // Act: invoke the method under test
        String testMessage = "warning message";
        subject.addWarn(testMessage);

        // Assert: verify that a WarnStatus was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertThat(captured, instanceOf(WarnStatus.class));
        assertThat(captured.getMessage(), is(testMessage));
        // The origin should be the subject itself (as returned by getDeclaredOrigin())
        assertThat(captured.getOrigin(), sameInstance(subject));
    }
}
