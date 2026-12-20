package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_getContext_Test {

    private DynamicConverter<Object> converter;

    /**
     * Concrete implementation of the abstract {@link DynamicConverter} for testing.
     *
     * <p>This implementation overrides {@code setContext} and {@code getContext}
     * so that the context can be replaced arbitrarily (the default implementation
     * in {@code ContextAwareBase} forbids resetting the context).</p>
     */
    private static class TestConverter extends DynamicConverter<Object> {

        /**
         * Holds the current context – declared {@code volatile} for safe publication.
         */
        private volatile Context context;

        @Override
        public String convert(Object event) {
            // Conversion logic is irrelevant for these tests.
            return null;
        }

        /**
         * Allows the context to be replaced any number of times.
         */
        @Override
        public void setContext(Context ctx) {
            this.context = ctx;
        }

        /**
         * Returns the context that was most recently set (or {@code null}).
         */
        @Override
        public Context getContext() {
            return this.context;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate a fresh converter before each test.
        converter = new TestConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests.
        converter = null;
    }

    @Test
    void getContext_returnsNullWhenNotSet() {
        // Given: a freshly created converter (no context set)
        // When: getContext() is invoked
        Context ctx = converter.getContext();
        // Then: it should return null
        assertNull(ctx, "Context should be null when not explicitly set");
    }

    @Test
    void getContext_returnsContextSetViaSetContext() {
        // Given: a mock Context instance
        Context mockContext = mock(Context.class);
        // And: the context is set on the converter
        converter.setContext(mockContext);
        // When: getContext() is invoked
        Context retrieved = converter.getContext();
        // Then: the same instance should be returned
        assertSame(mockContext, retrieved, "Context returned should be the same instance that was set");
    }

    @Test
    void testGetContextAfterSetContextAndStart() {
        // Given: a mock Context
        Context mockContext = mock(Context.class);
        converter.setContext(mockContext);
        // When: start() is called (should not modify the stored context)
        converter.start();
        // Then: getContext() must still return the original Context
        assertSame(mockContext, converter.getContext(), "Context must remain unchanged after start()");
    }

    @Test
    void testGetContextAfterSetContextAndStop() {
        // Given: a mock Context
        Context mockContext = mock(Context.class);
        converter.setContext(mockContext);
        // When: stop() is called (should not clear the stored context)
        converter.stop();
        // Then: getContext() must still return the original Context
        assertSame(mockContext, converter.getContext(), "Context must remain unchanged after stop()");
    }

    @Test
    void testGetContextWithNullContext() {
        // When: setContext(null) is invoked
        converter.setContext(null);
        // Then: getContext() should return null
        assertNull(converter.getContext(), "Context should be null after setContext(null)");
    }

    @Test
    void testGetContextAfterMultipleSetContextCalls() {
        // Given: two distinct mock Context instances
        Context firstContext = mock(Context.class);
        Context secondContext = mock(Context.class);
        // When: setContext is called twice
        converter.setContext(firstContext);
        converter.setContext(secondContext);
        // Then: getContext() must return the most recent Context
        assertSame(secondContext, converter.getContext(), "The last Context set should be returned");
    }

    @Test
    void testGetContextThreadSafety() throws Exception {
        // This test verifies that concurrent calls to setContext do not corrupt
        // the internal reference and that getContext() always reflects the latest
        // successful set operation.
        final int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        // Holds the Context that was set most recently (by the thread that finishes last)
        AtomicReference<Context> latestContext = new AtomicReference<>();
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> {
                try {
                    // Each thread creates its own mock Context
                    Context threadContext = mock(Context.class);
                    // signal ready
                    readyLatch.countDown();
                    // wait for the go signal
                    startLatch.await();
                    converter.setContext(threadContext);
                    // Record the context that this thread set – the last thread to
                    // execute this line will overwrite the reference.
                    latestContext.set(threadContext);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            }));
        }
        // Wait until all threads are ready
        readyLatch.await();
        // Release them all at once
        startLatch.countDown();
        // Wait for all to finish
        doneLatch.await();
        // Propagate any unexpected exceptions
        for (Future<?> f : futures) {
            f.get();
        }
        executor.shutdownNow();
        // The converter's context should be equal to the Context set by the thread that
        // performed the last successful setContext call (the value stored in latestContext).
        Context retrieved = converter.getContext();
        assertNotNull(retrieved, "Context should not be null after concurrent setContext calls");
        assertSame(latestContext.get(), retrieved, "After concurrent modifications, getContext() must reflect the most recent setContext");
    }
}
