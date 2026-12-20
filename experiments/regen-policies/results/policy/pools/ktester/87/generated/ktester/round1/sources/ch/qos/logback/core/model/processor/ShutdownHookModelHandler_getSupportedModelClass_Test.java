package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.Model;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class ShutdownHookModelHandler_getSupportedModelClass_Test {

    @Mock
    Context // mock provided by MockitoExtension
    mockContext;

    private ShutdownHookModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test
        handler = new ShutdownHookModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        handler = null;
    }

    @Test
    void getSupportedModelClass_returnsShutdownHookModelClass() {
        // When
        Class<ShutdownHookModel> result = handler.getSupportedModelClass();
        // Then
        assertEquals(ShutdownHookModel.class, result, "getSupportedModelClass() should return the ShutdownHookModel class");
    }

    /**
     * Multiple invocations on the same instance should return the same {@link Class} reference.
     */
    @Test
    void getSupportedModelClass_multipleInvocations_returnsSameReference() {
        Class<ShutdownHookModel> first = handler.getSupportedModelClass();
        Class<ShutdownHookModel> second = handler.getSupportedModelClass();
        assertSame(first, second, "Multiple calls should return the identical Class object (reference equality)");
    }

    /**
     * The method must never return {@code null}.
     */
    @Test
    void getSupportedModelClass_neverReturnsNull() {
        Class<?> result = handler.getSupportedModelClass();
        assertNotNull(result, "getSupportedModelClass() must never return null");
    }

    /**
     * Verify that the fully‑qualified name of the returned class matches the expected one.
     */
    @Test
    void getSupportedModelClass_hasExpectedFullyQualifiedName() {
        Class<?> result = handler.getSupportedModelClass();
        assertEquals("ch.qos.logback.core.model.ShutdownHookModel", result.getName(), "Returned Class should have the fully qualified name of ShutdownHookModel");
    }

    /**
     * The returned class should be assignable to {@link Model}, confirming it participates in the model hierarchy.
     */
    @Test
    void getSupportedModelClass_isAssignableToModel() {
        Class<?> result = handler.getSupportedModelClass();
        assertTrue(Model.class.isAssignableFrom(result), "ShutdownHookModel class must be assignable to the Model base type");
    }

    /**
     * Concurrency test: invoke {@code getSupportedModelClass()} from several threads and ensure
     * every thread receives the identical {@link Class} instance.
     */
    @Test
    void getSupportedModelClass_threadSafety_returnsSameReferenceAcrossThreads() throws Exception {
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<Class<?>>> futures = new ArrayList<>();
        // Submit tasks that simply call the method under test
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> handler.getSupportedModelClass()));
        }
        // Gather results
        List<Class<?>> results = new ArrayList<>();
        for (Future<Class<?>> f : futures) {
            results.add(f.get(1, TimeUnit.SECONDS));
        }
        executor.shutdownNow();
        // All results should be the same reference as the first one
        Class<?> first = results.get(0);
        for (int i = 1; i < results.size(); i++) {
            assertSame(first, results.get(i), "All threads should receive the same Class object instance");
        }
    }
}
