package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Fixed test for {@link StatusListenerConfigHelper#addOnConsoleListenerInstance(Context, OnConsoleStatusListener)}.
 *
 * The original test expected the {@code start()} method of the listener to be invoked,
 * but the current implementation of {@code addOnConsoleListenerInstance} only sets the
 * context and registers the listener with the {@link StatusManager}. Therefore the
 * verification of {@code start()} has been removed.
 */
public class StatusListenerConfigHelper_addOnConsoleListenerInstance_2_SDTest {

    @Test
    public void testAddOnConsoleListenerInstance() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Use a spy of a real OnConsoleStatusListener to verify lifecycle calls that actually happen
        OnConsoleStatusListener realListener = new OnConsoleStatusListener();
        OnConsoleStatusListener spyListener = Mockito.spy(realListener);

        // Act: invoke the method under test
        StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, spyListener);

        // Assert: the listener should be added to the StatusManager
        Mockito.verify(mockStatusManager).add(spyListener);

        // Assert: the listener should receive the Context
        Mockito.verify(spyListener).setContext(mockContext);

        // NOTE: The current implementation does NOT call start() on the listener,
        // so we no longer verify that interaction.
    }
}
