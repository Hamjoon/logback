package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LifeCycleManager#register(LifeCycle)}.
 */
public class LifeCycleManager_register_1_STest {

    @Test
    public void testRegister() {
        // Create a fresh manager.
        LifeCycleManager manager = new LifeCycleManager();

        // 1) Register a component *before* the manager is started.
        LifeCycle preStartComponent = Mockito.mock(LifeCycle.class);
        manager.register(preStartComponent);

        // The component must not have been started yet.
        Mockito.verify(preStartComponent, Mockito.never()).start();

        // Start the manager – this should start all previously‑registered components.
        // LifeCycleManager does not expose a start() method directly in this version,
        // but it implements the LifeCycle interface, so we invoke start() via that interface.
        ((LifeCycle) manager).start();

        // Verify that the pre‑started component received a start call exactly once.
        Mockito.verify(preStartComponent, Mockito.times(1)).start();

        // 2) Register a component *after* the manager has already been started.
        LifeCycle postStartComponent = Mockito.mock(LifeCycle.class);
        manager.register(postStartComponent);

        // The newly‑registered component must be started immediately.
        Mockito.verify(postStartComponent, Mockito.times(1)).start();
    }
}
