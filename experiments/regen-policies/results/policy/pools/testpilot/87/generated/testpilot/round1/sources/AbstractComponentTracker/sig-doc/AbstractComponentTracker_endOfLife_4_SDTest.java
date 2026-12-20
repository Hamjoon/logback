package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractComponentTracker#endOfLife(String)}.
 */
public class AbstractComponentTracker_endOfLife_4_SDTest {

    /**
     * Concrete implementation of {@link AbstractComponentTracker} that
     * exposes the protected component map for verification.
     */
    private static class TestTracker extends AbstractComponentTracker {

        TestTracker(Context context) {
            // The second argument is a human‑readable component type; any non‑null value works.
            super(context, "testComponent");
        }

        /** Returns the component stored under the given key (or {@code null}). */
        Object getComponent(String key) {
            return componentMap.get(key);
        }

        /** Returns the current number of tracked components. */
        int getComponentCount() {
            return componentMap.size();
        }
    }

    @Test
    public void testEndOfLife() {
        // --------------------------------------------------------------------
        // Arrange – create a mock Context and a mock StatusManager so that
        // AbstractComponentTracker can safely call addError/addWarn without NPE.
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        TestTracker tracker = new TestTracker(mockContext);
        String key = "myKey";
        Object component = new Object();

        // --------------------------------------------------------------------
        // Act – start the component's life and verify it is tracked.
        // --------------------------------------------------------------------
        tracker.startOfLife(key, component);
        assertEquals("Component should be tracked after startOfLife()", 1, tracker.getComponentCount());
        assertSame("Tracked component must be the same instance", component, tracker.getComponent(key));

        // --------------------------------------------------------------------
        // Act – end the component's life and verify it is removed.
        // --------------------------------------------------------------------
        tracker.endOfLife(key);
        assertEquals("Component map must be empty after endOfLife()", 0, tracker.getComponentCount());
        assertNull("Component should no longer be present after endOfLife()", tracker.getComponent(key));

        // --------------------------------------------------------------------
        // Act – call endOfLife again with a non‑existent key; verify a warning is logged.
        // --------------------------------------------------------------------
        tracker.endOfLife(key);

        // Verify that a warning status containing the word "not found" was added.
        Mockito.verify(mockStatusManager).add(Mockito.argThat((Status s) ->
                s.getMessage() != null && s.getMessage().contains("not found")
        ));
    }
}
