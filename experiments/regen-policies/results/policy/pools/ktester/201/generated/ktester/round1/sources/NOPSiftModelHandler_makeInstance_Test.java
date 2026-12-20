package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NOPSiftModelHandler_makeInstance_Test {

    // -------------------------------------------------------------------------
    @Mock
    Context // a mocked Context, sufficient for the test
    mockContext;

    // -------------------------------------------------------------------------
    private static class ArgumentsHolder {

        final Context context;

        final ModelInterpretationContext ic;

        final String description;

        ArgumentsHolder(Context ctx, ModelInterpretationContext ic, String desc) {
            this.context = ctx;
            this.ic = ic;
            this.description = desc;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    // -------------------------------------------------------------------------
    private static Context extractInternalContext(NOPSiftModelHandler handler) {
        // ModelHandlerBase (the superclass) most likely holds a field of type Context.
        // We use reflection to locate the first field assignable from Context.
        Class<?> clazz = handler.getClass();
        while (clazz != null) {
            for (Field f : clazz.getDeclaredFields()) {
                if (Context.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    try {
                        return (Context) f.get(handler);
                    } catch (IllegalAccessException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
            clazz = clazz.getSuperclass();
        }
        fail("Unable to locate Context field inside NOPSiftModelHandler");
        // unreachable
        return null;
    }

    // -------------------------------------------------------------------------
//     private static Stream<ArgumentsHolder> edgeCaseProvider() {
//         return Stream.of(// context = null, ic = mock
//         new ArgumentsHolder(null, mock(ModelInterpretationContext.class), "nullContext"), // context = mock, ic = null
//         new ArgumentsHolder(mock(Context.class), null, "nullIC"), // both null
//         new ArgumentsHolder(null, null, "bothNull"));
//     }

    // -------------------------------------------------------------------------
    @Test
    void makeInstance_returnsNonNullHandlerWithProvidedContext() {
        // GIVEN – a real ModelInterpretationContext that wraps the mocked Context
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        // WHEN – the static factory method is invoked
        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(mockContext, mic);
        // THEN – a non‑null handler of the expected type is returned
        assertNotNull(handler, "makeInstance should not return null");
        assertTrue(handler instanceof NOPSiftModelHandler, "Returned object should be an instance of NOPSiftModelHandler");
    }

    @ParameterizedTest(name = "makeInstance with {2}")
    @MethodSource("edgeCaseProvider")
    void makeInstance_handlesNullArgumentsGracefully(ArgumentsHolder args) {
        // WHEN – invoke the factory method with the supplied arguments
        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(args.context, args.ic);
        // THEN – a non‑null handler must be returned and no exception is thrown
        assertNotNull(handler, "Handler must not be null even when arguments are null");
        // Verify that the internal context matches the supplied one (may be null)
        Context internal = extractInternalContext(handler);
        assertSame(args.context, internal, "Internal Context should be exactly the supplied Context (including null)");
    }

    // -------------------------------------------------------------------------
    @Test
    void makeInstance_returnsDistinctInstancesForRepeatedCalls() {
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        NOPSiftModelHandler h1 = NOPSiftModelHandler.makeInstance(mockContext, mic);
        NOPSiftModelHandler h2 = NOPSiftModelHandler.makeInstance(mockContext, mic);
        assertNotSame(h1, h2, "Each call to makeInstance must produce a new object");
    }

    @Test
    void makeInstance_returnsDistinctInstancesWhenBothArgsAreNull() {
        NOPSiftModelHandler h1 = NOPSiftModelHandler.makeInstance(null, null);
        NOPSiftModelHandler h2 = NOPSiftModelHandler.makeInstance(null, null);
        assertNotSame(h1, h2, "Even with null arguments a fresh instance must be created each time");
    }

    // -------------------------------------------------------------------------
//     @Test
//     void makeInstance_ignoresModelInterpretationContextEvenIfItThrows() {
//         // Create a MIC mock that would throw if any method were called.
//         // We do not configure any behaviour because the factory must not touch it.
//         ModelInterpretationContext badMic = mock(ModelInterpretationContext.class);
//         // The factory should *not* interact with the MIC, therefore no exception should surface
//         NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(mockContext, badMic);
//         assertNotNull(handler, "Handler must be created even if MIC is hostile");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void makeInstance_doesNotInvokeMethodsOnContextEvenIfItThrows() {
//         // Context mock that throws on any method call
//         Context explodingContext = mock(Context.class);
//         // Force getName() (or any method we choose) to throw
//         Mockito.doAnswer(invocation -> {
//             throw new RuntimeException("Context method invoked");
//         }).when(explodingContext).getName();
//         // The factory should simply store the reference without invoking any method
//         NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(explodingContext, null);
//         assertNotNull(handler, "Handler must be created even when Context methods throw");
//         // Verify the stored reference is exactly the explodingContext
//         Context internal = extractInternalContext(handler);
//         assertSame(explodingContext, internal, "Handler should store the supplied Context reference unchanged");
//     }

    // -------------------------------------------------------------------------
    @Test
    void makeInstance_isThreadSafeWhenCreatedConcurrently() throws Exception {
        final int THREAD_COUNT = 20;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        List<Callable<NOPSiftModelHandler>> tasks = new ArrayList<>();
        // shared mocks – they are thread‑safe because they are immutable for our usage
        Context sharedContext = mockContext;
        ModelInterpretationContext sharedMic = new ModelInterpretationContext(mockContext);
        for (int i = 0; i < THREAD_COUNT; i++) {
            tasks.add(() -> NOPSiftModelHandler.makeInstance(sharedContext, sharedMic));
        }
        List<Future<NOPSiftModelHandler>> futures = executor.invokeAll(tasks);
        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor did not terminate in time");
        Set<NOPSiftModelHandler> distinctHandlers = new HashSet<>();
        for (Future<NOPSiftModelHandler> f : futures) {
            // will re‑throw any exception
            NOPSiftModelHandler handler = f.get();
            assertNotNull(handler, "Handler returned from thread must not be null");
            distinctHandlers.add(handler);
        }
        // All handlers must be distinct – size must equal thread count
        assertEquals(THREAD_COUNT, distinctHandlers.size(), "Each thread should receive a distinct NOPSiftModelHandler instance");
    }
}