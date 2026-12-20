package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ImportModelHandler_makeInstance_Test {

    private Context context;

    private ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh real Context and ModelInterpretationContext for the default tests.
        context = new ContextBase();
        mic = new ModelInterpretationContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        context = null;
        mic = null;
    }

    @Test
    void makeInstance_returnsImportModelHandlerWithGivenContext() {
        // GIVEN – a valid Context and a ModelInterpretationContext (the latter is not used
        // by the current implementation of makeInstance but is part of the method signature).
        // WHEN
        ModelHandlerBase handler = ImportModelHandler.makeInstance(context, mic);
        // THEN
        assertNotNull(handler, "makeInstance should not return null");
        assertTrue(handler instanceof ImportModelHandler, "makeInstance should return an instance of ImportModelHandler");
        // No direct accessor for the stored context, but we can at least ensure the instance
        // is of the expected concrete type. Further behavior is covered by other tests.
    }

    @Test
    void makeInstance_acceptsNullContext() {
        // GIVEN
        Context nullContext = null;
        // WHEN / THEN
        // The current implementation does not guard against null, so it should still create an object.
        // If the implementation changes to throw NPE, this test will fail, signalling a contract change.
        ModelHandlerBase handler = ImportModelHandler.makeInstance(nullContext, mic);
        assertNotNull(handler, "Handler should be created even when context is null");
        assertTrue(handler instanceof ImportModelHandler, "Handler created with null context should still be ImportModelHandler");
    }

    @Test
    void makeInstance_nullModelInterpretationContext() {
        // Group: Null ModelInterpretationContext
        // Verify that a null ModelInterpretationContext does not affect creation.
        ModelHandlerBase handler = ImportModelHandler.makeInstance(context, null);
        assertNotNull(handler, "Handler should be created even when ModelInterpretationContext is null");
        assertTrue(handler instanceof ImportModelHandler, "Returned object must be an ImportModelHandler");
    }

    @Test
    void makeInstance_bothArgumentsNull() {
        // Group: Both arguments null
        // Ensure that the method safely handles both parameters being null.
        ModelHandlerBase handler = ImportModelHandler.makeInstance(null, null);
        assertNotNull(handler, "Handler should be created when both arguments are null");
        assertTrue(handler instanceof ImportModelHandler, "Returned object must still be an ImportModelHandler");
    }

    @Test
    void makeInstance_distinctInstances() {
        // Group: Distinct instances
        // Verify that each call creates a fresh object.
        ModelHandlerBase first = ImportModelHandler.makeInstance(context, mic);
        ModelHandlerBase second = ImportModelHandler.makeInstance(context, mic);
        assertNotSame(first, second, "Two calls should return distinct ImportModelHandler instances");
    }

    @Test
    void makeInstance_returnTypeVerification() {
        // Group: Return type verification
        // Confirm that the declared return type is satisfied and the runtime type is correct.
        ModelHandlerBase handler = ImportModelHandler.makeInstance(null, null);
        assertNotNull(handler, "Handler must not be null");
        assertTrue(handler instanceof ModelHandlerBase, "Handler must be an instance of ModelHandlerBase (declared return type)");
        assertTrue(handler instanceof ImportModelHandler, "Runtime type must be ImportModelHandler");
    }

    @Test
    void makeInstance_contextPropagation_reflection() throws Exception {
        // Group: Context propagation (reflection)
        // Using reflection, ensure that the constructor stores the provided Context unchanged.
        Context customContext = mock(Context.class);
        ModelHandlerBase handler = ImportModelHandler.makeInstance(customContext, mic);
        // The private field is named "context". It may be declared in the superclass,
        // so we walk the class hierarchy until we find it.
        Field ctxField = null;
        Class<?> cls = handler.getClass();
        while (cls != null) {
            try {
                ctxField = cls.getDeclaredField("context");
                break;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        assertNotNull(ctxField, "Unable to locate the 'context' field via reflection");
        ctxField.setAccessible(true);
        Object storedContext = ctxField.get(handler);
        assertSame(customContext, storedContext, "The internal 'context' field should reference the supplied customContext instance");
    }

    @Test
    void makeInstance_nullContext_fieldCheck() throws Exception {
        // Group: Null Context with non‑null ModelInterpretationContext – field check
        // When a null Context is supplied, the internal field should be null.
        ModelHandlerBase handler = ImportModelHandler.makeInstance(null, mic);
        // Locate the private 'context' field as in the previous test.
        Field ctxField = null;
        Class<?> cls = handler.getClass();
        while (cls != null) {
            try {
                ctxField = cls.getDeclaredField("context");
                break;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        assertNotNull(ctxField, "Unable to locate the 'context' field via reflection");
        ctxField.setAccessible(true);
        Object storedContext = ctxField.get(handler);
        assertNull(storedContext, "Internal 'context' field should be null when null is supplied");
    }

    @Test
    void makeInstance_multipleConcurrentCreations() throws Exception {
        // Group: Multiple concurrent creations
        // Spawn several threads that each invoke makeInstance; verify no race condition.
        final int THREAD_COUNT = 20;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        List<Future<ModelHandlerBase>> futures = new ArrayList<>();
        for (int i = 0; i < THREAD_COUNT; i++) {
            futures.add(executor.submit(() -> {
                // each thread uses its own mock Context to avoid accidental sharing
                Context threadContext = mock(Context.class);
                return ImportModelHandler.makeInstance(threadContext, mic);
            }));
        }
        // Collect results
        Set<ModelHandlerBase> instances = new HashSet<>();
        for (Future<ModelHandlerBase> f : futures) {
            ModelHandlerBase handler = f.get(5, TimeUnit.SECONDS);
            assertNotNull(handler, "Handler created in concurrent thread must not be null");
            assertTrue(handler instanceof ImportModelHandler, "Handler created concurrently must be an ImportModelHandler");
            instances.add(handler);
        }
        // All instances must be distinct
        assertEquals(THREAD_COUNT, instances.size(), "Each concurrent call should produce a distinct ImportModelHandler instance");
        executor.shutdownNow();
    }
}
