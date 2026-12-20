package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DynamicConverter_addWarn_13_STest {

    @Test
    public void testAddWarn() {
        // Arrange: mock Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a concrete instance of DynamicConverter (anonymous subclass)
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not used in this test
            }
        };
        // Set the mocked context
        converter.setContext(mockContext);

        // Act: invoke addWarn with a message and an exception
        String testMessage = "Test warning message";
        RuntimeException testException = new RuntimeException("Test exception");
        converter.addWarn(testMessage, testException);

        // Assert: capture the Status that was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertNotNull("Status should not be null", capturedStatus);
        // Verify level is WARN
        assertEquals("Status level should be WARN", Status.WARN, capturedStatus.getLevel());
        // Verify message and throwable are correctly set
        assertThat(capturedStatus.getMessage(), is(testMessage));
        assertSame("Throwable should be the same instance passed to addWarn", testException, capturedStatus.getThrowable());
    }
}
