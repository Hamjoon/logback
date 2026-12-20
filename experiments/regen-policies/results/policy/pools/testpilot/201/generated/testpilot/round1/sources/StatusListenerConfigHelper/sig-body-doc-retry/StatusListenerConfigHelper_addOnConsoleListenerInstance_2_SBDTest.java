package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusListenerConfigHelper#addOnConsoleListenerInstance(Context, OnConsoleStatusListener)}.
 */
public class StatusListenerConfigHelper_addOnConsoleListenerInstance_2_SBDTest {

    @Test
    public void testAddOnConsoleListenerInstance() {
        // Arrange: mock the required collaborators
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        OnConsoleStatusListener mockListener = Mockito.mock(OnConsoleStatusListener.class);

        // Context should return the mocked StatusManager
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Simulate successful addition to the StatusManager
        Mockito.when(mockStatusManager.add(mockListener)).thenReturn(true);

        // Act: invoke the method under test
        StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, mockListener);

        // Assert: verify interactions
        // 1. The listener must have its context set
        Mockito.verify(mockListener).setContext(mockContext);
        // 2. The listener must be added to the StatusManager
        Mockito.verify(mockStatusManager).add(mockListener);
        // 3. Because the addition succeeded, the listener must be started
        Mockito.verify(mockListener).start();
        // 4. The context must have been queried for its StatusManager
        Mockito.verify(mockContext).getStatusManager();

        // No other unexpected interactions should have occurred
        Mockito.verifyNoMoreInteractions(mockContext, mockStatusManager, mockListener);
    }
}
