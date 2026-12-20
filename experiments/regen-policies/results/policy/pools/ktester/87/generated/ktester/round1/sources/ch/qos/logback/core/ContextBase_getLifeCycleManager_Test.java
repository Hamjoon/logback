package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.LifeCycle;
import java.lang.reflect.Field;
import java.util.Set;

class ContextBase_getLifeCycleManager_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that only initialises internal maps.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        context = null;
    }

    @Test
    @DisplayName("getLifeCycleManager() creates a manager lazily")
    void lazyCreation() {
        // The first call must return a non‑null manager.
        LifeCycleManager manager = context.getLifeCycleManager();
        assertNotNull(manager, "LifeCycleManager should be created on first call");
    }

    @Test
    @DisplayName("getLifeCycleManager() returns the same instance on repeated calls")
    void singletonBehaviour() {
        LifeCycleManager first = context.getLifeCycleManager();
        LifeCycleManager second = context.getLifeCycleManager();
        assertSame(first, second, "Subsequent calls must return the same LifeCycleManager instance");
    }

    @Test
    @DisplayName("LifeCycleManager is functional after retrieval")
    void managerFunctionality() throws Exception {
        LifeCycleManager manager = context.getLifeCycleManager();
        // Register a dummy LifeCycle component.
        LifeCycle dummy = new LifeCycle() {

            @Override
            public void start() {
            }

            @Override
            public void stop() {
            }

            @Override
            public boolean isStarted() {
                return false;
            }
        };
        manager.register(dummy);
        // Use reflection to access the internal components collection,
        // because LifeCycleManager does not expose a public accessor for it.
        Field componentsField = manager.getClass().getDeclaredField("components");
        componentsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<LifeCycle> components = (Set<LifeCycle>) componentsField.get(manager);
        assertTrue(components.contains(dummy), "Registered component should be present in the manager");
    }
}
