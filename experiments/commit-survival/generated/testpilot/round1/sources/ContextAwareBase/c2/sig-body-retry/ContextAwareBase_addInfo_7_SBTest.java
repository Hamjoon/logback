package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

/**
 * Tests for {@link ContextAwareBase#addInfo(String, Throwable)}.
 */
public class ContextAwareBase_addInfo_7_SBTest {

    @Test
    public void testAddInfo() {
        // Arrange: create a concrete instance of ContextAwareBase
        ContextAwareBase aware = new ContextAwareBase() { };

        // Mock the StatusManager
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);

        // Mock a Context that returns the mocked StatusManager
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Inject the mocked Context (which in turn injects the mocked StatusManager)
        aware.setContext(mockContext);

        String expectedMessage = "sample info message";
        RuntimeException expectedThrowable = new RuntimeException("sample cause");

        // Act: invoke the method under test
        aware.addInfo(expectedMessage, expectedThrowable);

        // Assert: verify that a single InfoStatus was added with correct data
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an InfoStatus", capturedStatus instanceof InfoStatus);
        assertEquals("Message should match", expectedMessage, capturedStatus.getMessage());
        assertSame("Throwable should be the same instance", expectedThrowable, capturedStatus.getThrowable());

        // The origin should be the concrete class name of the ContextAwareBase instance
        assertEquals("Origin should be the declaring class name",
                aware.getClass().getName(),
                capturedStatus.getOrigin());
    }
}
