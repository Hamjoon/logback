package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import javax.naming.Context;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class MockInitialContextFactory_getContext_Test {

    /**
     * Mocked instance that will be stored in {@code MockInitialContextFactory.mic}.
     */
    private MockInitialContext mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for every test method.
        mockContext = mock(MockInitialContext.class);
        // Directly assign the mock to the static field so that the default
        // state of the factory is “initialized”.
        MockInitialContextFactory.mic = mockContext;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the static field so that subsequent tests start from a clean state.
        MockInitialContextFactory.mic = null;
        mockContext = null;
    }

    @Test
    @DisplayName("getContext() returns the context that was set in the static field")
    void getContextReturnsStoredContext() {
        // When
        MockInitialContext result = MockInitialContextFactory.getContext();
        // Then
        assertSame(mockContext, result, "getContext() should return the same instance that was stored in MockInitialContextFactory.mic");
    }

    @Test
    @DisplayName("getContext() returns null when no context has been initialized")
    void getContextReturnsNullWhenUninitialized() {
        // Given: clear the static field explicitly
        MockInitialContextFactory.mic = null;
        // When
        MockInitialContext result = MockInitialContextFactory.getContext();
        // Then
        assertNull(result, "When mic is not initialized, getContext() should return null");
    }

    @Test
    @DisplayName("After initialize() a non‑null MockInitialContext instance is returned")
    void getContextAfterSuccessfulInitialization() {
        // Ensure the static field is cleared so that initialize() does the work.
        MockInitialContextFactory.mic = null;
        // When
        MockInitialContextFactory.initialize();
        // Then
        MockInitialContext result = MockInitialContextFactory.getContext();
        assertNotNull(result, "initialize() should create a non‑null MockInitialContext");
    }

    @Test
    @DisplayName("Multiple getContext() calls after initialization return the same instance")
    void identityPreservationAfterMultipleCalls() {
        // Reset and initialise freshly.
        MockInitialContextFactory.mic = null;
        MockInitialContextFactory.initialize();
        MockInitialContext first = MockInitialContextFactory.getContext();
        MockInitialContext second = MockInitialContextFactory.getContext();
        assertSame(first, second, "Subsequent calls must return the exact same instance");
    }

    @Test
    @DisplayName("Re‑initialization replaces the previous MockInitialContext instance")
    void reinitializationCreatesNewInstance() {
        // First initialization
        MockInitialContextFactory.mic = null;
        MockInitialContextFactory.initialize();
        MockInitialContext firstInstance = MockInitialContextFactory.getContext();
        // Second initialization
        MockInitialContextFactory.initialize();
        MockInitialContext secondInstance = MockInitialContextFactory.getContext();
        assertNotNull(firstInstance);
        assertNotNull(secondInstance);
        assertNotSame(firstInstance, secondInstance, "A second call to initialize() should replace the old instance with a new one");
    }

    @Test
    @DisplayName("Manual assignment via reflection is reflected by getContext()")
    void manualAssignmentViaReflection() throws Exception {
        // Create a distinct mock that we will inject via reflection.
        MockInitialContext customMock = mock(MockInitialContext.class);
        // Use reflection to set the static field (even though it is package‑private,
        // we demonstrate the technique as required by the specification).
        Field micField = MockInitialContextFactory.class.getDeclaredField("mic");
        micField.setAccessible(true);
        // static field => null target
        micField.set(null, customMock);
        // When
        MockInitialContext result = MockInitialContextFactory.getContext();
        // Then
        assertSame(customMock, result, "getContext() must return the instance that was manually assigned via reflection");
    }

    @Test
    @DisplayName("Transition from null to non‑null after initialize()")
    void transitionFromNullToNonNull() {
        // Start with a clean slate.
        MockInitialContextFactory.mic = null;
        // First call – should be null.
        assertNull(MockInitialContextFactory.getContext(), "Before any initialization, getContext() must return null");
        // Perform initialization.
        MockInitialContextFactory.initialize();
        // Second call – must be non‑null.
        assertNotNull(MockInitialContextFactory.getContext(), "After initialize(), getContext() must return a non‑null instance");
    }

    @Test
    @DisplayName("Concurrent access safety: multiple threads calling initialize() and getContext()")
    void concurrentAccessSafety() throws InterruptedException, ExecutionException {
        // Ensure a clean start.
        MockInitialContextFactory.mic = null;
        int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<MockInitialContext>> futures = new ArrayList<>();
        // Each task will wait on the latch, then call initialize() followed by getContext().
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> {
                // synchronize start
                startLatch.await();
                MockInitialContextFactory.initialize();
                return MockInitialContextFactory.getContext();
            }));
        }
        // Release all threads simultaneously.
        startLatch.countDown();
        // Collect results.
        List<MockInitialContext> results = new ArrayList<>();
        for (Future<MockInitialContext> f : futures) {
            // propagate any exception
            results.add(f.get());
        }
        executor.shutdownNow();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor should terminate promptly");
        // Verify that every thread observed a non‑null instance.
        for (MockInitialContext ctx : results) {
            assertNotNull(ctx, "Each thread must see a non‑null MockInitialContext");
        }
        // All observed instances should be the same reference (the last successful initialize()).
        MockInitialContext first = results.get(0);
        for (MockInitialContext ctx : results) {
            assertSame(first, ctx, "All threads should see the same static MockInitialContext instance");
        }
    }
}
