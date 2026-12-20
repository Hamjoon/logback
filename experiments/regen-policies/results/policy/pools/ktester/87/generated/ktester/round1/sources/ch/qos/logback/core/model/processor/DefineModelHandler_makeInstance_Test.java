package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.DefineModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import ch.qos.logback.core.spi.ConfigurationEvent;
import java.lang.reflect.Field;
// import ch.qos.logback.core.BasicContext;

@ExtendWith(MockitoExtension.class)
class DefineModelHandler_makeInstance_Test {

    @Mock
    Context // injected by MockitoExtension
    mockContext;

    @Mock
    ModelInterpretationContext // injected by MockitoExtension
    mockMic;

    /**
     * Very small {@link Context} stub that records a name.
     * Extends {@link BasicContext} so that all other {@link Context}
     * contract methods are already implemented.
     */
//     private static class MockContext extends BasicContext {

        private final String name;

        MockContext(String name) {
            this.name = name;
        }

//         @Override
//         public String getName() {
//             return name;
//         }
    }

    /**
     * Minimal stub for {@link ModelInterpretationContext}.
     * The real class requires a {@link Context} in its constructor,
     * so we forward a dummy {@link MockContext}.
     */
    private static class MockModelInterpretationContext extends ModelInterpretationContext {

        MockModelInterpretationContext() {
//             super(new MockContext("mic"));
        }
    }

    /**
     * Retrieves the {@code Context} stored inside a {@link DefineModelHandler}
     * instance via reflection. The field is defined in the superclass
     * {@code ModelHandlerBase}.
     */
    private static Context getStoredContext(DefineModelHandler handler) throws Exception {
        Class<?> superClass = handler.getClass().getSuperclass();
        Field ctxField = superClass.getDeclaredField("context");
        ctxField.setAccessible(true);
        return (Context) ctxField.get(handler);
    }

    /**
     * Retrieves a private field value from {@link DefineModelHandler} using reflection.
     */
    private static Object getPrivateField(DefineModelHandler handler, String fieldName) throws Exception {
        Field f = DefineModelHandler.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(handler);
    }

//     private static Stream<Arguments> provideCreateInstanceCases() {
//         Context mockCtx = new MockContext("testContext");
//         Context firstCtx = new MockContext("first");
//         // The proxy case is not required for the current assertions; we keep the
//         // same set of arguments as the original intent.
//         return Stream.of(Arguments.of("non‑null Context and non‑null MIC", mockCtx, new MockModelInterpretationContext()), Arguments.of("null Context and non‑null MIC", null, new MockModelInterpretationContext()), Arguments.of("non‑null Context and null MIC", firstCtx, null), Arguments.of("different instances on successive calls", firstCtx, new MockModelInterpretationContext()));
//     }

    @Test
    void makeInstanceCreatesDefineModelHandler() {
        // given – mockContext and mockMic are already prepared by Mockito
        // when
        DefineModelHandler handler = DefineModelHandler.makeInstance(mockContext, mockMic);
        // then
        Assertions.assertNotNull(handler, "Handler should not be null");
        Assertions.assertTrue(handler instanceof DefineModelHandler, "Returned instance should be of type DefineModelHandler");
    }

    @Test
    void makeInstanceWithNullContextReturnsHandler() {
        // when
        DefineModelHandler handler = DefineModelHandler.makeInstance(null, mockMic);
        // then
        Assertions.assertNotNull(handler, "Handler should be created even when context is null");
    }

    /**
     * --------------------------------------------------------------------
     * Group: makeInstance creates DefineModelHandler instance
     * --------------------------------------------------------------------
     */
    @ParameterizedTest(name = "{index} => context={0}, ic={1}, description={2}")
    @MethodSource("provideCreateInstanceCases")
    void makeInstanceCreatesInstance(String description, Context ctx, ModelInterpretationContext ic) throws Exception {
        // when
        DefineModelHandler handler = DefineModelHandler.makeInstance(ctx, ic);
        // then
        Assertions.assertNotNull(handler, description + " – handler must not be null");
        Assertions.assertTrue(handler instanceof DefineModelHandler, description + " – correct type");
        // verify that the internal context reference equals the supplied one (may be null)
        Context stored = getStoredContext(handler);
        Assertions.assertSame(ctx, stored, description + " – stored context should be the same reference");
    }

//     @Test
//     void makeInstanceReturnsDistinctObjectsOnSuccessiveCalls() {
//         Context ctx = new MockContext("first");
//         DefineModelHandler h1 = DefineModelHandler.makeInstance(ctx, new MockModelInterpretationContext());
//         DefineModelHandler h2 = DefineModelHandler.makeInstance(ctx, new MockModelInterpretationContext());
//         Assertions.assertNotSame(h1, h2, "Each call should return a fresh instance (no singleton behavior)");
//     }

    /**
     * --------------------------------------------------------------------
     * Group: makeInstance default field initialization
     * --------------------------------------------------------------------
     */
//     @Test
//     void makeInstanceDefaultFieldInitialization() throws Exception {
//         Context ctx = new MockContext("defaultFields");
//         DefineModelHandler handler = DefineModelHandler.makeInstance(ctx, new MockModelInterpretationContext());
//         Assertions.assertFalse((Boolean) getPrivateField(handler, "inError"), "inError should be false by default");
//         Assertions.assertNull(getPrivateField(handler, "definer"), "definer should be null by default");
//         Assertions.assertNull(getPrivateField(handler, "propertyName"), "propertyName should be null by default");
//         Assertions.assertNull(getPrivateField(handler, "scope"), "scope should be null by default");
//     }

    /**
     * --------------------------------------------------------------------
     * Group: makeInstance with custom Context implementation
     * --------------------------------------------------------------------
     */
//     @Test
//     void makeInstanceWithAnonymousContextImplementation() throws Exception {
//         // Use another MockContext instance to mimic an “anonymous” implementation.
//         Context anonymousCtx = new MockContext("custom");
//         DefineModelHandler handler = DefineModelHandler.makeInstance(anonymousCtx, null);
//         Context stored = getStoredContext(handler);
//         Assertions.assertSame(anonymousCtx, stored, "Handler must store the exact anonymous Context instance");
//     }

    /**
     * --------------------------------------------------------------------
     * Group: makeInstance with proxy Context
     * --------------------------------------------------------------------
     */
    @Test
    void makeInstanceWithProxyContext() throws Exception {
        // A simple dynamic proxy that implements all Context methods.
        Context proxyCtx = (Context) java.lang.reflect.Proxy.newProxyInstance(DefineModelHandler_makeInstance_Test.class.getClassLoader(), new Class[] { Context.class }, (proxy, method, args) -> {
            Class<?> ret = method.getReturnType();
            if (ret == String.class && "getName".equals(method.getName())) {
                return "proxyContext";
            }
            if (ret == boolean.class) {
                return false;
            }
            // void or other reference types – return null
            return null;
        });
        DefineModelHandler handler = DefineModelHandler.makeInstance(proxyCtx, new MockModelInterpretationContext());
        Context stored = getStoredContext(handler);
        Assertions.assertSame(proxyCtx, stored, "Handler must store the exact proxy Context instance");
    }

    /**
     * --------------------------------------------------------------------
     * Group: makeInstance thread safety
     * --------------------------------------------------------------------
     */
//     @Test
//     void makeInstanceThreadSafety() throws Exception {
//         final int THREAD_COUNT = 20;
//         final Context sharedCtx = new MockContext("sharedContext");
//         ExecutorService exec = Executors.newFixedThreadPool(THREAD_COUNT);
//         try {
//             List<Callable<DefineModelHandler>> tasks = new ArrayList<>();
//             for (int i = 0; i < THREAD_COUNT; i++) {
//                 tasks.add(() -> DefineModelHandler.makeInstance(sharedCtx, new MockModelInterpretationContext()));
//             }
//             List<Future<DefineModelHandler>> futures = exec.invokeAll(tasks);
//             Set<DefineModelHandler> distinctHandlers = new HashSet<>();
//             for (Future<DefineModelHandler> f : futures) {
//                 // re‑throws any exception
//                 DefineModelHandler h = f.get();
//                 Assertions.assertNotNull(h, "Handler created in thread must not be null");
//                 distinctHandlers.add(h);
//                 Assertions.assertSame(sharedCtx, getStoredContext(h), "All handlers should hold the same Context reference");
//             }
//             Assertions.assertEquals(THREAD_COUNT, distinctHandlers.size(), "Each thread should receive a distinct handler instance");
//         } finally {
//             exec.shutdownNow();
//         }
//     }

    /**
     * --------------------------------------------------------------------
     * Group: makeInstance with Context that throws on equals/hashCode
     * --------------------------------------------------------------------
     */
//     @Test
//     void makeInstanceWithContextThrowingEqualsAndHashCode() throws Exception {
//         Context trickyCtx = new MockContext("tricky") {
// 
//             @Override
//             public boolean equals(Object o) {
//                 throw new RuntimeException("equals not allowed");
//             }
// 
//             @Override
//             public int hashCode() {
//                 throw new RuntimeException("hashCode not allowed");
//             }
//         };
//         // The factory must NOT invoke equals() or hashCode() on the supplied context.
//         DefineModelHandler handler = DefineModelHandler.makeInstance(trickyCtx, null);
//         Assertions.assertNotNull(handler, "Handler should be created even if Context misbehaves");
//         Assertions.assertSame(trickyCtx, getStoredContext(handler), "Handler must store the exact Context instance without calling equals/hashCode");
//     }
}