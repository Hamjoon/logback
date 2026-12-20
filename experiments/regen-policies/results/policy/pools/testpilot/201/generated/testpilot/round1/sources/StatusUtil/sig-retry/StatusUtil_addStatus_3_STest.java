package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusUtil_addStatus_3_STest {

    @Test
    public void testAddStatus() {
        // Arrange: mock the Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Arrange: mock a component that implements ContextAware and returns the mocked Context
        ContextAware mockComponent = Mockito.mock(ContextAware.class);
        Mockito.when(mockComponent.getContext()).thenReturn(mockContext);

        // Create a concrete Status instance with the mocked component as its origin
        InfoStatus status = new InfoStatus("test message", mockComponent);

        // Act: obtain a StatusUtil instance for the mocked context and invoke the method under test
        StatusUtil statusUtil = StatusUtil.getInstance(mockContext);
        statusUtil.addStatus(status);

        // Assert: verify that the status was added to the StatusManager exactly once
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(status);
    }
}
