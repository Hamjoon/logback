package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContextAwareBase_addInfo_6_SBTest {

    @Test
    public void testAddInfo() {
        // Arrange: create a concrete instance of the abstract ContextAwareBase
        ContextAwareBase subject = new ContextAwareBase() {};

        // Mock Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Wire the mocks into the subject
        subject.setContext(mockContext);

        // Act: invoke the method under test
        String testMessage = "sample info message";
        subject.addInfo(testMessage);

        // Assert: verify that an InfoStatus was added with correct message and origin
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        // The StatusManager API defines an `add(Status)` method, not `addStatus(Status)`.
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertThat(captured, instanceOf(InfoStatus.class));
        assertThat(captured.getMessage(), is(testMessage));
        // The origin should be the concrete class name of the subject
        assertThat(captured.getOrigin(), is(subject.getClass().getName()));
    }
}
