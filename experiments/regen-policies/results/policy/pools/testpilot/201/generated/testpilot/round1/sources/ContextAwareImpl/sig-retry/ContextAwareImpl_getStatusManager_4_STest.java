package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextAwareImpl#getStatusManager()}.
 */
public class ContextAwareImpl_getStatusManager_4_STest {

    @Test
    public void testGetStatusManager() {
        // ----- Scenario 1: Context is set and provides a StatusManager -----
        // ContextAwareImpl requires a Context and a name (Object) in its constructor.
        ContextAwareImpl contextAware = new ContextAwareImpl(null, new Object());

        // create mocks
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);

        // stub the context to return the mocked StatusManager
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // inject the mock context
        contextAware.setContext(mockContext);

        // first call should retrieve the manager from the context
        StatusManager smFirst = contextAware.getStatusManager();
        assertThat(smFirst, Matchers.sameInstance(mockStatusManager));

        // subsequent calls should return the same instance (cached)
        StatusManager smSecond = contextAware.getStatusManager();
        assertThat(smSecond, Matchers.sameInstance(smFirst));

        // ----- Scenario 2: No context is set -----
        ContextAwareImpl noContextAware = new ContextAwareImpl(null, new Object());

        // without a context the implementation must still return a non‑null manager
        StatusManager smNoContext = noContextAware.getStatusManager();
        assertNotNull("StatusManager should never be null even when no Context is set", smNoContext);
        // the returned manager should implement StatusManager
        assertTrue(smNoContext instanceof StatusManager);
    }
}
