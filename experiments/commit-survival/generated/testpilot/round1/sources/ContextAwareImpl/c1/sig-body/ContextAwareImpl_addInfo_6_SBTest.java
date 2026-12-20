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

public class ContextAwareImpl_addInfo_6_SBTest {

    @Test
    public void testAddInfo() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the object under test and inject the mocked context
        ContextAwareImpl contextAware = new ContextAwareImpl();
        contextAware.setContext(mockContext);

        // Act: invoke the method under test
        String testMessage = "sample info message";
        contextAware.addInfo(testMessage);

        // Assert: verify that a single InfoStatus was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertThat("Captured status should be an InfoStatus", capturedStatus, instanceOf(InfoStatus.class));
        assertThat("Message should match the one supplied to addInfo", capturedStatus.getMessage(), is(testMessage));
        assertThat("Origin should be the ContextAwareImpl instance", capturedStatus.getOrigin(), sameInstance(contextAware));
    }
}
