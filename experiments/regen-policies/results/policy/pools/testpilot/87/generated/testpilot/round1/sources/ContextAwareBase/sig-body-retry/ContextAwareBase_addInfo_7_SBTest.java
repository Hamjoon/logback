package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Tests for {@link ContextAwareBase#addInfo(String, Throwable)}.
 */
public class ContextAwareBase_addInfo_7_SBTest {

    @Test
    public void testAddInfo() {
        // Arrange: create a concrete instance of ContextAwareBase
        ContextAwareBase base = new ContextAwareBase() {
            // no extra behaviour needed
        };

        // Mock the StatusManager
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);

        // Mock a Context that returns the mocked StatusManager
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Inject the mocked Context into the base instance
        base.setContext(mockContext);

        // Prepare test data
        String testMessage = "sample info message";
        RuntimeException testException = new RuntimeException("test cause");

        // Act: invoke the method under test
        base.addInfo(testMessage, testException);

        // Assert: capture the status that was added to the manager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();

        // The status must be an InfoStatus
        assertTrue("Status should be an instance of InfoStatus", capturedStatus instanceof InfoStatus);
        InfoStatus infoStatus = (InfoStatus) capturedStatus;

        // Verify message, throwable and origin
        assertEquals("Message should match", testMessage, infoStatus.getMessage());
        assertSame("Throwable should be the same instance", testException, infoStatus.getThrowable());

        // getOrigin() returns the concrete class name of the ContextAwareBase instance
        String expectedOrigin = base.getClass().getName();
        assertEquals("Origin should be the declaring class name", expectedOrigin, infoStatus.getOrigin());
    }
}
