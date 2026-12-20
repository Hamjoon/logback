package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.ImportModel;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

@ExtendWith(MockitoExtension.class)
class ImportModelHandler_getSupportedModelClass_Test {

    private Context context;

    private ImportModelHandler handler;

    // Named subclass for clarity
    static class MyImportModelHandler extends ImportModelHandler {

        MyImportModelHandler(Context ctx) {
            super(ctx);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Context and ImportModelHandler before each test
        context = new ContextBase();
        handler = new ImportModelHandler(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure isolation between tests
        handler = null;
        context = null;
    }

    @Test
    void getSupportedModelClass_returnsImportModelClass() {
        // When
        Class<ImportModel> supportedClass = handler.getSupportedModelClass();
        // Then
        assertNotNull(supportedClass, "Supported model class should not be null");
        assertEquals(ImportModel.class, supportedClass, "ImportModelHandler should support ImportModel class");
    }

    @Test
    void getSupportedModelClass_isDeterministic() {
        Class<ImportModel> first = handler.getSupportedModelClass();
        Class<ImportModel> second = handler.getSupportedModelClass();
        assertSame(first, second, "Multiple invocations must return the identical Class object");
    }

    @Test
    void getSupportedModelClass_isAssignableToImportModel() {
        Class<ImportModel> clazz = handler.getSupportedModelClass();
        assertTrue(ImportModel.class.isAssignableFrom(clazz), "Returned class must be assignable to ImportModel");
    }

    /* -------------------------------------------------------------
     * Reflection based visibility & accessibility tests
     * ------------------------------------------------------------- */
    @Test
    void getSupportedModelClass_reflection_modifiersProtected() throws Exception {
        Method method = ImportModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        assertTrue(Modifier.isProtected(method.getModifiers()), "Method getSupportedModelClass should be protected");
    }

    @Test
    void getSupportedModelClass_reflection_invokeSuccessfully() throws Exception {
        Method method = ImportModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        // bypass Java access checks
        method.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<ImportModel> result = (Class<ImportModel>) method.invoke(handler);
        assertEquals(ImportModel.class, result, "Reflective invocation should return ImportModel.class");
    }

    /* -------------------------------------------------------------
     * Subclass inheritance behavior tests
     * ------------------------------------------------------------- */
    @Test
    void getSupportedModelClass_subclassAnonymous_inheritsBehavior() {
        // Anonymous subclass that does NOT override the method
        ImportModelHandler anonymousSubclass = new ImportModelHandler(context) {
        };
        Class<ImportModel> result = anonymousSubclass.getSupportedModelClass();
        assertEquals(ImportModel.class, result, "Anonymous subclass must inherit ImportModel.class support");
    }

    @Test
    void getSupportedModelClass_subclassNamed_inheritsBehavior() {
        MyImportModelHandler namedSubclass = new MyImportModelHandler(context);
        Class<ImportModel> result = namedSubclass.getSupportedModelClass();
        assertEquals(ImportModel.class, result, "Named subclass must inherit ImportModel.class support");
    }

    /* -------------------------------------------------------------
     * Concurrency safety tests
     * ------------------------------------------------------------- */
    @Test
    void getSupportedModelClass_concurrency_allEqual() throws Exception {
        final int THREAD_COUNT = 20;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        CountDownLatch readyLatch = new CountDownLatch(THREAD_COUNT);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<Class<?>>> futures = new ArrayList<>();
        for (int i = 0; i < THREAD_COUNT; i++) {
            futures.add(executor.submit(() -> {
                // signal readiness
                readyLatch.countDown();
                // wait for the start signal
                startLatch.await();
                return handler.getSupportedModelClass();
            }));
        }
        // Ensure all threads are ready before releasing them
        readyLatch.await();
        // fire!
        startLatch.countDown();
        // Collect results
        List<Class<?>> results = new ArrayList<>();
        for (Future<Class<?>> f : futures) {
            // rethrow any exception as test failure
            results.add(f.get());
        }
        executor.shutdownNow();
        // All returned Class objects must be the same reference
        Class<?> first = results.get(0);
        for (Class<?> c : results) {
            assertSame(first, c, "All threads must receive the identical Class instance");
        }
    }

    @Test
    void getSupportedModelClass_concurrency_noExceptions() throws Exception {
        final int THREAD_COUNT = 20;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        List<Callable<Void>> tasks = new ArrayList<>();
        for (int i = 0; i < THREAD_COUNT; i++) {
            tasks.add(() -> {
                // The call itself should never throw
                handler.getSupportedModelClass();
                return null;
            });
        }
        // invokeAll will wait for all tasks and propagate exceptions
        List<Future<Void>> futures = executor.invokeAll(tasks);
        executor.shutdownNow();
        for (Future<Void> f : futures) {
            // get() will re‑throw any exception that occurred inside the task
            f.get();
        }
        // If we reach here, no thread threw an exception
        assertTrue(true, "Concurrent invocations completed without exceptions");
    }

    /* -------------------------------------------------------------
     * ClassLoader and primitive type consistency tests
     * ------------------------------------------------------------- */
    @Test
    void getSupportedModelClass_classLoaderConsistency() {
        Class<ImportModel> returned = handler.getSupportedModelClass();
        ClassLoader returnedLoader = returned.getClassLoader();
        ClassLoader importModelLoader = ImportModel.class.getClassLoader();
        assertSame(importModelLoader, returnedLoader, "ClassLoader of returned class must match ImportModel's ClassLoader");
    }

    @Test
    void getSupportedModelClass_isNotPrimitive() {
        Class<ImportModel> returned = handler.getSupportedModelClass();
        assertFalse(returned.isPrimitive(), "Returned class must not be a primitive type");
    }
}
