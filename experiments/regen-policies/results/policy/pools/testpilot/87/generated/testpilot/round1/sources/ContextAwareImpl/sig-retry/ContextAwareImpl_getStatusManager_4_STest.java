package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class ContextAwareImpl_getStatusManager_4_STest {

    @Test
    public void testGetStatusManager() {
        // ----- Scenario 1: Context is provided -----
        // Mock a Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a ContextAwareImpl with the mocked Context.
        // The constructor of ContextAwareImpl expects a Context and an origin Object.
        ContextAwareImpl awareWithContext = new ContextAwareImpl(mockContext, null);

        // First call should retrieve the StatusManager from the Context
        StatusManager smFirst = awareWithContext.getStatusManager();
        assertThat(smFirst, sameInstance(mockStatusManager));

        // Verify that Context#getStatusManager() was invoked exactly once
        Mockito.verify(mockContext, Mockito.times(1)).getStatusManager();

        // Second call should return the cached instance without invoking the Context again
        StatusManager smSecond = awareWithContext.getStatusManager();
        assertThat(smSecond, sameInstance(mockStatusManager));
        Mockito.verifyNoMoreInteractions(mockContext);

        // ----- Scenario 2: No Context (null) -----
        // Create a ContextAwareImpl with a null Context (and null origin)
        ContextAwareImpl awareWithoutContext = new ContextAwareImpl(null, null);

        // First call should create a default StatusManager (implementation provided by Logback)
        StatusManager smNullFirst = awareWithoutContext.getStatusManager();
        assertNotNull(smNullFirst);
        // We only assert that it implements StatusManager; the concrete class may vary across versions
        assertThat(smNullFirst, instanceOf(StatusManager.class));

        // Second call should return the same instance (cached)
        StatusManager smNullSecond = awareWithoutContext.getStatusManager();
        assertThat(smNullSecond, sameInstance(smNullFirst));
    }
}
