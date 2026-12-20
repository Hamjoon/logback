package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextAwareImpl#addStatus(Status)}.
 */
public class ContextAwareImpl_addStatus_5_STest {

    @Test
    public void testAddStatus() {
        // ----- arrange -----
        // Mock Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        // When the context is asked for its StatusManager, return the mock
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the object under test with a valid context (the constructor requires Context and origin)
        ContextAwareImpl contextAware = new ContextAwareImpl(mockContext, null);

        // Create a status instance to be added
        Status infoStatus = new InfoStatus("info message", null);
        Status errorStatus = new ErrorStatus("error message", null);

        // ----- act -----
        // Add a status while a valid context is present
        contextAware.addStatus(infoStatus);
        // Remove the context to test the null‑context branch
        contextAware.setContext(null);
        // Add another status; this should be a no‑op and must not throw
        contextAware.addStatus(errorStatus);

        // ----- assert -----
        // Verify that the status manager received exactly one call with the first status
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(infoStatus);
        // No interaction should have happened for the second status because the context was null
        Mockito.verifyNoMoreInteractions(mockStatusManager);
    }
}
