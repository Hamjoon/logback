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
        // The tests focus on the lazy initialisation behaviour, so we instantiate
        // the LazyContextBase directly.
//         context = new LazyContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep each test isolated.
        clearInvocations(mockLifeCycleManager);
        // Ensure each test starts with a fresh context.
        context = null;
    }

//     @Test
//     void register_ForwardsComponentToLifeCycleManager() {
//         // GIVEN
//         LifeCycle component = new DummyLifeCycle();
//         // WHEN
//         context.register(component);
//         // THEN
//         verify(context.getMockManager(), times(1)).register(component);
//         assertEquals(1, context.getManagerCreationCount(), "Manager should be created exactly once on first registration");
//     }

//     @Test
//     void register_MultipleCalls_ForwardEachTime() {
//         // GIVEN
//         LifeCycle first = new DummyLifeCycle();
//         LifeCycle second = new DummyLifeCycle();
//         // WHEN
//         context.register(first);
//         context.register(second);
//         // THEN
//         InOrder inOrder = inOrder(context.getMockManager());
//         inOrder.verify(context.getMockManager()).register(first);
//         inOrder.verify(context.getMockManager()).register(second);
//         assertEquals(1, context.getManagerCreationCount(), "Manager must be created only once even after several registrations");
//     }

//     @Test
//     void register_NullComponent_DelegatesNullToManager() {
//         // GIVEN
//         LifeCycle nullComponent = null;
//         // WHEN
//         context.register(nullComponent);
//         // THEN
//         verify(context.getMockManager(), times(1)).register(nullComponent);
//         assertEquals(1, context.getManagerCreationCount(), "Manager should still be created even when a null component is registered");
//     }

//     @Test
//     void register_FirstCall_CreatesManagerLazily() {
//         // No manager should exist before any call.
//         assertNull(context.getMockManager(), "Manager must be null before first register()");
//         assertEquals(0, context.getManagerCreationCount(), "No manager should have been created yet");
//         // First registration triggers creation.
//         LifeCycle component = new DummyLifeCycle();
//         context.register(component);
//         assertNotNull(context.getMockManager(), "Manager should be created on first register()");
//         assertEquals(1, context.getManagerCreationCount(), "Exactly one manager instance must be created");
//         verify(context.getMockManager(), times(1)).register(component);
//     }

//     @Test
//     void register_SubsequentCalls_ReuseSameManager() {
//         // First call creates the manager.
//         LifeCycle first = new DummyLifeCycle();
//         context.register(first);
//         LifeCycle second = new DummyLifeCycle();
//         context.register(second);
//         // Manager must still be the same instance.
//         assertEquals(1, context.getManagerCreationCount(), "Manager must not be recreated on subsequent registrations");
//         verify(context.getMockManager(), times(1)).register(first);
//         verify(context.getMockManager(), times(1)).register(second);
//     }

//     @Test
//     void register_ConcurrentCalls_LazyInitIsThreadSafe() throws Exception {
//         // Two distinct components that will be registered from different threads.
//         LifeCycle component1 = mock(LifeCycle.class);
//         LifeCycle component2 = mock(LifeCycle.class);
//         CountDownLatch ready = new CountDownLatch(2);
//         CountDownLatch start = new CountDownLatch(1);
//         ExecutorService exec = Executors.newFixedThreadPool(2);
//         Runnable task1 = () -> {
//             ready.countDown();
//             try {
//                 start.await();
//                 context.register(component1);
//             } catch (InterruptedException ignored) {
//             }
//         };
//         Runnable task2 = () -> {
//             ready.countDown();
//             try {
//                 start.await();
//                 context.register(component2);
//             } catch (InterruptedException ignored) {
//             }
//         };
//         exec.submit(task1);
//         exec.submit(task2);
//         // Ensure both threads are ready, then let them run concurrently.
//         ready.await();
//         start.countDown();
//         exec.shutdown();
//         assertTrue(exec.awaitTermination(5, TimeUnit.SECONDS), "Threads did not finish in time");
//         // Exactly one manager must have been created.
//         assertEquals(1, context.getManagerCreationCount(), "Lazy initialization must be performed only once even under concurrency");
//         // Both components must be forwarded to the same manager.
//         verify(context.getMockManager(), times(1)).register(component1);
//         verify(context.getMockManager(), times(1)).register(component2);
//     }

//     @Test
//     void register_ConcurrentCalls_SameComponentRegisteredTwice() throws Exception {
//         LifeCycle component = mock(LifeCycle.class);
//         CountDownLatch ready = new CountDownLatch(2);
//         CountDownLatch start = new CountDownLatch(1);
//         ExecutorService exec = Executors.newFixedThreadPool(2);
//         Runnable task = () -> {
//             ready.countDown();
//             try {
//                 start.await();
//                 context.register(component);
//             } catch (InterruptedException ignored) {
//             }
//         };
//         exec.submit(task);
//         exec.submit(task);
//         ready.await();
//         start.countDown();
//         exec.shutdown();
//         assertTrue(exec.awaitTermination(5, TimeUnit.SECONDS), "Threads did not finish in time");
//         assertEquals(1, context.getManagerCreationCount(), "Only one manager should be created for concurrent registrations");
//         verify(context.getMockManager(), times(2)).register(component);
//     }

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