package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.model.Model;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.IntStream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShutdownHookModelHandler_getSupportedModelClass_Test {

    @Mock
    Context // mock for the constructor dependency
    mockContext;

    // instance under test
    ShutdownHookModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor of ShutdownHookModelHandler expects a Context
        handler = new ShutdownHookModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the handler reference to help GC and avoid accidental reuse
        handler = null;
    }

    @Test
    void getSupportedModelClass_returnsShutdownHookModelClass() {
        // GIVEN – the handler has been created in the @BeforeEach method
        // WHEN
        Class<ShutdownHookModel> result = handler.getSupportedModelClass();
        // THEN
        assertNotNull(result, "The returned class should not be null");
        assertEquals(ShutdownHookModel.class, result, "getSupportedModelClass() should return ShutdownHookModel.class");
    }

    @Test
    @DisplayName("getSupportedModelClass() returns the exact ShutdownHookModel class")
    void getSupportedModelClass_returnsExactClass() {
        // WHEN
        Class<ShutdownHookModel> result = handler.getSupportedModelClass();
        // THEN
        assertNotNull(result, "The returned class should not be null");
        assertEquals(ShutdownHookModel.class, result, "getSupportedModelClass() should return ShutdownHookModel.class");
    }

    @Test
    @DisplayName("Returned class is never null (even on a fresh handler)")
    void getSupportedModelClass_neverReturnsNull() {
        assertNotNull(handler.getSupportedModelClass(), "Even a freshly constructed handler must not return null");
    }

    @Test
    @DisplayName("Returned class is assignable to Model")
    void getSupportedModelClass_isAssignableToModel() {
        Class<?> clazz = handler.getSupportedModelClass();
        assertTrue(Model.class.isAssignableFrom(clazz), "ShutdownHookModel should implement/extend Model");
    }

    @Test
    @DisplayName("Returned class name matches the fully‑qualified name")
    void getSupportedModelClass_fullyQualifiedNameMatches() {
        Class<?> clazz = handler.getSupportedModelClass();
        assertEquals("ch.qos.logback.core.model.ShutdownHookModel", clazz.getName(), "Fully‑qualified class name must match the expected value");
    }

    @Test
    @DisplayName("Method returns correct class after internal state is altered")
    void getSupportedModelClass_ignoresInternalStateChanges() {
        // mutate internal fields (package‑private, same package as the test)
        handler.inError = true;
        handler.hook = mock(ShutdownHook.class);
        Class<ShutdownHookModel> result = handler.getSupportedModelClass();
        assertEquals(ShutdownHookModel.class, result, "State changes must not affect the returned class");
    }

    @Test
    @DisplayName("Multiple consecutive calls return the identical Class reference")
    void getSupportedModelClass_multipleCallsReturnSameReference() {
        Class<?> first = handler.getSupportedModelClass();
        for (int i = 0; i < 5; i++) {
            Class<?> next = handler.getSupportedModelClass();
            assertSame(first, next, "Each invocation should return the same Class object (identity)");
        }
    }

    @Test
    @DisplayName("A brand‑new handler instance returns the same class")
    void getSupportedModelClass_newInstanceConsistency() {
        ShutdownHookModelHandler freshHandler = new ShutdownHookModelHandler(mockContext);
        assertEquals(ShutdownHookModel.class, freshHandler.getSupportedModelClass(), "A newly created handler must still return ShutdownHookModel.class");
    }

    @Test
    @DisplayName("Concurrent invocations on the same instance return identical Class objects")
    void getSupportedModelClass_threadSafety() throws InterruptedException, ExecutionException {
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            List<Callable<Class<?>>> tasks = new ArrayList<>();
            for (int i = 0; i < threadCount; i++) {
                tasks.add(() -> handler.getSupportedModelClass());
            }
            List<Future<Class<?>>> futures = executor.invokeAll(tasks);
            // Collect results and verify identity
            Class<?> first = futures.get(0).get();
            for (Future<Class<?>> f : futures) {
                assertSame(first, f.get(), "All threads must receive the same Class reference");
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("Invoking getSupportedModelClass() never throws an exception")
    void getSupportedModelClass_noExceptionThrown() {
        assertDoesNotThrow(() -> handler.getSupportedModelClass(), "Method should never throw an exception");
    }
}
