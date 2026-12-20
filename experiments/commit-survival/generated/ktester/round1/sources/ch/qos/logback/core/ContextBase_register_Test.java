package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
// import ch.qos.logback.core.spi.LifeCycleManager;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import java.util.List;
import java.util.ArrayList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContextBase_register_Test {

    @Mock
    LifeCycleManager mockLifeCycleManager; // injected by MockitoExtension

    private ContextBase context;

    /**
     * Minimal {@link ContextBase} that returns a supplied {@link LifeCycleManager}.
     */
    private static class TestContextBase extends ContextBase {

        private final LifeCycleManager manager;

        TestContextBase(LifeCycleManager manager) {
            this.manager = manager;
        }

        @Override
        protected LifeCycleManager getLifeCycleManager() {
            return manager;
        }
    }

    /**
     * ContextBase that returns {@code null} from {@code getLifeCycleManager()}.
     */
    private static class NullManagerContextBase extends ContextBase {

        @Override
        protected LifeCycleManager getLifeCycleManager() {
            return null;
        }
    }

    /**
     * ContextBase whose {@code getLifeCycleManager()} throws an {@link IllegalStateException}.
     */
    private static class ThrowingManagerContextBase extends ContextBase {

        @Override
        protected LifeCycleManager getLifeCycleManager() {
            throw new IllegalStateException("manager broken");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a ContextBase subclass that returns the mocked LifeCycleManager.
        context = new TestContextBase(mockLifeCycleManager);
    }

    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(
                Arguments.of(new RuntimeException()),
                Arguments.of(new IllegalArgumentException()),
                Arguments.of(new IllegalStateException()),
                Arguments.of(new RuntimeException("custom")),
                Arguments.of(new AssertionError())
        );
    }

    @Test
    void register_delegatesToLifeCycleManager() {
        // GIVEN
        LifeCycle component = mock(LifeCycle.class);
        // WHEN
        context.register(component);
        // THEN
        verify(mockLifeCycleManager, times(1)).register(component);
    }

    /* -------------------------------------------------------------
     *  Null handling
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("register(null) throws NullPointerException")
    void register_nullComponent_throwsNPE() {
        assertThrows(NullPointerException.class, () -> context.register(null));
    }

    @Test
    @DisplayName("register with null LifeCycleManager throws NullPointerException")
    void register_nullLifeCycleManager_throwsNPE() {
        // ContextBase that returns null from getLifeCycleManager()
        ContextBase ctx = new NullManagerContextBase();
        LifeCycle component = mock(LifeCycle.class);
        assertThrows(NullPointerException.class, () -> ctx.register(component));
    }

    /* -------------------------------------------------------------
     *  Exception propagation from LifeCycleManager
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: manager throws {0}")
    @MethodSource("exceptionProvider")
    void register_managerThrowsException_propagates(Throwable toThrow) {
        LifeCycle component = mock(LifeCycle.class);
        doThrow(toThrow).when(mockLifeCycleManager).register(component);
        Throwable thrown = assertThrows(toThrow.getClass(), () -> context.register(component));
        assertSame(toThrow, thrown);
    }

    /* -------------------------------------------------------------
     *  Verify that register does not start the component
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("register does NOT invoke component.start()")
    void register_doesNotStartComponent() {
        LifeCycle component = mock(LifeCycle.class);
        context.register(component);
        verify(component, never()).start();
    }

    /* -------------------------------------------------------------
     *  Component implements additional interface (AutoCloseable)
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("register forwards component that also implements AutoCloseable")
    void register_componentWithExtraInterface_isForwarded() {
        LifeCycle component = mock(LifeCycle.class, withSettings().extraInterfaces(AutoCloseable.class));
        context.register(component);
        verify(mockLifeCycleManager, times(1)).register(component);
    }

    /* -------------------------------------------------------------
     *  Equality semantics – no deduplication performed by ContextBase
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("register forwards component even if equals() returns true for previous component")
    void register_equalComponents_areBothRegistered() {
        LifeCycle first = mock(LifeCycle.class);
        LifeCycle second = mock(LifeCycle.class);
        // Stub equals to return true when comparing second to first
        when(second.equals(first)).thenReturn(true);
        context.register(first);
        context.register(second);
        verify(mockLifeCycleManager).register(first);
        verify(mockLifeCycleManager).register(second);
    }

    /* -------------------------------------------------------------
     *  Thread‑safety test – concurrent registration of distinct components
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("register is thread‑safe: each distinct component is registered exactly once")
    void register_concurrentCalls_registerEachComponentOnce() throws Exception {
        // Three distinct mock components
        LifeCycle compA = mock(LifeCycle.class);
        LifeCycle compB = mock(LifeCycle.class);
        LifeCycle compC = mock(LifeCycle.class);
        List<LifeCycle> components = List.of(compA, compB, compC);
        ExecutorService exec = Executors.newFixedThreadPool(3);
        CountDownLatch ready = new CountDownLatch(components.size());
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        for (LifeCycle c : components) {
            futures.add(exec.submit(() -> {
                ready.countDown();
                try {
                    start.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                context.register(c);
                return null;
            }));
        }
        // Wait until all threads are ready, then fire them simultaneously
        assertTrue(ready.await(2, TimeUnit.SECONDS), "Threads did not become ready in time");
        start.countDown();
        // Ensure all tasks complete
        for (Future<?> f : futures) {
            f.get(2, TimeUnit.SECONDS);
        }
        exec.shutdownNow();
        // Verify each component was registered exactly once
        for (LifeCycle c : components) {
            verify(mockLifeCycleManager, times(1)).register(c);
        }
    }

    /* -------------------------------------------------------------
     *  getLifeCycleManager() throws IllegalStateException
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("register propagates IllegalStateException from getLifeCycleManager()")
    void register_getLifeCycleManagerThrows_propagates() {
        ContextBase ctx = new ThrowingManagerContextBase();
        LifeCycle component = mock(LifeCycle.class);
        IllegalStateException ise = assertThrows(IllegalStateException.class, () -> ctx.register(component));
        assertEquals("manager broken", ise.getMessage());
    }
}