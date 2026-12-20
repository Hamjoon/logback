package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextAwareBase#addError(String, Throwable)}.
 */
public class ContextAwareBase_addError_11_SBTest {

    /**
     * A minimal concrete subclass of {@link ContextAwareBase} used for testing.
     */
    private static class TestAware extends ContextAwareBase {
        // No additional behaviour needed.
    }

    @Test
    public void testAddError() {
        // Arrange: create the test subject and its collaborators.
        TestAware aware = new TestAware();

        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        aware.setContext(mockContext);

        String expectedMessage = "Something went wrong";
        RuntimeException expectedThrowable = new RuntimeException("boom");

        // Act: invoke the method under test.
        aware.addError(expectedMessage, expectedThrowable);

        // Assert: verify that a single ErrorStatus was added with correct details.
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertTrue("Captured status should be an ErrorStatus", captured instanceof ErrorStatus);
        ErrorStatus errorStatus = (ErrorStatus) captured;

        assertEquals("Message should match", expectedMessage, errorStatus.getMessage());
        assertSame("Throwable should be the same instance", expectedThrowable, errorStatus.getThrowable());

        // The origin may be stored as the object's toString() representation (class name + hashcode)
        // or as the class name itself, depending on the Logback version. We therefore only
        // assert that it starts with the concrete subclass's fully‑qualified name.
        String origin = errorStatus.getOrigin();
        assertNotNull("Origin should not be null", origin);
        assertTrue("Origin should start with the concrete subclass name",
                origin.startsWith(aware.getClass().getName()));
    }
}
