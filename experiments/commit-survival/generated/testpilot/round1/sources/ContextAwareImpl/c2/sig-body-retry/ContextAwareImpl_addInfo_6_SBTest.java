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

    /**
     * A minimal concrete subclass that simply forwards the protected constructor of
     * {@link ContextAwareImpl}. This allows us to instantiate the class under test.
     */
    private static class TestContextAware extends ContextAwareImpl {
        TestContextAware(Context context, String name) {
            super(context, name);
        }
    }

    @Test
    public void testAddInfo() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the object under test
        TestContextAware ca = new TestContextAware(mockContext, "myTest");

        // Act: invoke the method under test
        String testMessage = "Hello, Logback!";
        ca.addInfo(testMessage);

        // Assert: verify that a single InfoStatus was added with the correct message and origin
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertNotNull("Status should not be null", captured);
        assertThat("Status should be an InfoStatus", captured, instanceOf(InfoStatus.class));
        assertEquals("Message should match the one supplied to addInfo", testMessage, captured.getMessage());

        // In the current Logback implementation the origin of the status is the name
        // supplied to the ContextAwareImpl constructor, not the instance itself.
        assertEquals("Origin of the status should be the name passed to the constructor",
                "myTest", captured.getOrigin());
    }
}
