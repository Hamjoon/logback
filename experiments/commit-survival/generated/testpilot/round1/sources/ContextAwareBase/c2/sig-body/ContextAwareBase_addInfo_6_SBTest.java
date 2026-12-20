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

    // Simple concrete subclass of ContextAwareBase to be tested
    private static class TestableContextAware extends ContextAwareBase {
        // no additional behavior needed
    }

    @Test
    public void testAddInfo() {
        // Arrange
        String testMessage = "sample info message";

        // Mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create instance under test and inject the mocked context
        TestableContextAware ca = new TestableContextAware();
        ca.setContext(mockContext);

        // Act
        ca.addInfo(testMessage);

        // Assert
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());
        Status capturedStatus = statusCaptor.getValue();

        // The status must be an InfoStatus with the correct message and origin
        assertThat(capturedStatus, instanceOf(InfoStatus.class));
        assertEquals(testMessage, capturedStatus.getMessage());
        assertSame(ca, capturedStatus.getOrigin());

        // No other interactions with the status manager
        Mockito.verifyNoMoreInteractions(mockStatusManager);
    }
}
