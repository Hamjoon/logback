package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;

/**
 * Test for {@link StatusUtil#addError(Object, String, Throwable)}.
 */
public class StatusUtil_addError_6_SBTest {

    @Test
    public void testAddError() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the StatusUtil and inject the mocked Context
        StatusUtil statusUtil = new StatusUtil();
        statusUtil.setContext(mockContext);

        // Test data
        Object caller = new Object();
        String msg = "test error message";
        RuntimeException throwable = new RuntimeException("boom");

        // Act: invoke the method under test
        statusUtil.addError(caller, msg, throwable);

        // Assert: verify that an ErrorStatus with the correct properties was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an ErrorStatus", capturedStatus instanceof ErrorStatus);
        ErrorStatus errorStatus = (ErrorStatus) capturedStatus;

        assertEquals("Message should match", msg, errorStatus.getMessage());
        assertSame("Caller (origin) should be the same object", caller, errorStatus.getOrigin());
        assertSame("Throwable should be the same instance", throwable, errorStatus.getThrowable());
    }
}
