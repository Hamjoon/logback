package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
// import ch.qos.logback.core.spi.LifeCycleManager;

// import ch.qos.logback.core.spi.LifeCycleManager;
@ExtendWith(MockitoExtension.class)
class ContextBase_register_Test {

    /**
     * Mocked LifeCycleManager that will receive the registration call.
     */
    @Mock
    private LifeCycleManager mockLifeCycleManager;

    /**
     * Context under test – a thin wrapper exposing the protected manager.
     */
    private InstrumentedContextBase context;

    /**
     * Subclass {@link ContextBase} that returns the injected manager.
     */
    private static class InstrumentedContextBase extends ContextBase {

        private final LifeCycleManager manager;

        InstrumentedContextBase(LifeCycleManager manager) {
            this.manager = manager;
        }

        @Override
        protected LifeCycleManager getLifeCycleManager() {
            return manager;
        }
    }

    /**
     * Simple {@link LifeCycle} implementation used as a registration target.
     */
    private static class DummyLifeCycle implements LifeCycle {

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
    }

    /**
     * Subclass of {@link ContextBase} that lazily creates a mocked
     * {@link LifeCycleManager}. The mock is created only once – the first time
     * {@code getLifeCycleManager()} is called – allowing the tests to verify
     * lazy initialization and to count how many times the manager is created.
     */
    private static class LazyContextBase extends ContextBase {

        private LifeCycleManager manager;

        private final AtomicInteger creationCount = new AtomicInteger(0);

        /**
         * Returns the (mocked) manager, creating it lazily on first call.
         */
        @Override
        protected synchronized LifeCycleManager getLifeCycleManager() {
            if (manager == null) {
                manager = mock(LifeCycleManager.class);
                creationCount.incrementAndGet();
            }
            return manager;
        }

        /**
         * Helper for tests – how many manager instances have been created?
         */
        int getManagerCreationCount() {
            return creationCount.get();
        }

        /**
         * Helper for tests – the mock manager that was created (may be {@code null} before first use).
         */
        LifeCycleManager getMockManager() {
            return manager;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate the LazyContextBase for each test.
//         context = new LazyContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep each test isolated.
        clearInvocations(mockLifeCycleManager);
        // Ensure each test starts with a fresh context.
        context = null;
    }

    @Test
    void register_AfterStop_ThrowsIllegalStateException() {
        // Arrange – start and then stop the context.
        context.start();
        context.stop();
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> context.register(new DummyLifeCycle()), "Registering after stop() should raise IllegalStateException");
        assertNotNull(ex.getMessage());
    }

    @Test
    void register_AfterReset_ThrowsIllegalStateException() {
        // Arrange – reset clears internal structures.
        context.reset();
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> context.register(new DummyLifeCycle()), "Registering after reset() should raise IllegalStateException");
        assertNotNull(ex.getMessage());
    }
}