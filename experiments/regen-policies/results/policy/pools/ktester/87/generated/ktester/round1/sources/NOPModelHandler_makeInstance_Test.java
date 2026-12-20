package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import java.util.function.Function;
import org.junit.jupiter.api.Test;

@ExtendWith(MockitoExtension.class)
class NOPModelHandler_makeInstance_Test {

    @Mock
    Context // mock for the Context dependency
    mockContext;

    /**
     * Simple holder for the parameters used by the {@link ParameterizedTest}.
     */
    private static class TestCase {

        Function<Context, Context> contextSupplier;

        Function<Context, ModelInterpretationContext> icSupplier;

        String description;

        TestCase(Function<Context, Context> contextSupplier, Function<Context, ModelInterpretationContext> icSupplier, String description) {
            this.contextSupplier = contextSupplier;
            this.icSupplier = icSupplier;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Retrieves the {@code Context} field from {@link ModelHandlerBase} (the superclass of
     * {@link NOPModelHandler}) via reflection.
     *
     * @param handler the handler instance
     * @return the stored {@link Context}
     * @throws ReflectiveOperationException if the field cannot be accessed
     */
    private static Context extractContext(NOPModelHandler handler) throws ReflectiveOperationException {
        // 1️⃣ try to locate a field called "context" in the class hierarchy
        Class<?> cls = handler.getClass();
        while (cls != null) {
            try {
                Field f = cls.getDeclaredField("context");
                f.setAccessible(true);
                return (Context) f.get(handler);
            } catch (NoSuchFieldException ignored) {
                cls = cls.getSuperclass();
            }
        }
        // 2️⃣ fall back to the public getter (the current, supported way)
        return (Context) handler.getClass().getMethod("getContext").invoke(handler);
    }

    /**
     * Parameter provider for successful creation cases.
     *
     * Each {@link TestCase} holds the input parameters and the expected description.
     */
    private static Stream<TestCase> successfulCreationProvider() {
        return Stream.of(// 1. Normal case – non‑null ModelInterpretationContext
        new TestCase(// identity context supplier
        ctx -> ctx, // creates a MIC using the supplied context
        ctx -> new ModelInterpretationContext(ctx), "Creates a NOPModelHandler with a valid Context; the ModelInterpretationContext argument is ignored."), // 2. ModelInterpretationContext is null – still should succeed
        new TestCase(ctx -> ctx, ctx -> null, "ModelInterpretationContext is null; the method should still create an instance because the argument is not used."));
    }

    /**
     * Verify that {@code NOPModelHandler.makeInstance} creates a non‑null
     * {@link NOPModelHandler} instance and that the method does not depend
     * on the {@link ModelInterpretationContext} argument.
     */
    @Test
    void makeInstanceCreatesHandler() {
        // GIVEN
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        // WHEN
        NOPModelHandler handler = NOPModelHandler.makeInstance(mockContext, mic);
        // THEN
        assertNotNull(handler, "makeInstance should not return null");
        assertTrue(handler instanceof NOPModelHandler, "Returned object should be an instance of NOPModelHandler");
    }

    /**
     * Ensure that passing a different {@link ModelInterpretationContext}
     * does not affect the creation of the handler.
     */
    @Test
    void makeInstanceIgnoresModelInterpretationContext() {
        // GIVEN
        ModelInterpretationContext mic1 = new ModelInterpretationContext(mockContext);
        ModelInterpretationContext mic2 = new ModelInterpretationContext(mockContext);
        // WHEN
        NOPModelHandler handler1 = NOPModelHandler.makeInstance(mockContext, mic1);
        NOPModelHandler handler2 = NOPModelHandler.makeInstance(mockContext, mic2);
        // THEN
        assertNotNull(handler1);
        assertNotNull(handler2);
        // Both handlers should be distinct instances but of the same type.
        assertNotSame(handler1, handler2, "Each call should produce a new handler instance");
        assertTrue(handler1 instanceof NOPModelHandler);
        assertTrue(handler2 instanceof NOPModelHandler);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("successfulCreationProvider")
    void makeInstance_successfulCreation(TestCase tc) throws Exception {
        // GIVEN
        Context ctx = tc.contextSupplier.apply(mockContext);
        ModelInterpretationContext mic = tc.icSupplier.apply(mockContext);
        // WHEN
        NOPModelHandler handler = NOPModelHandler.makeInstance(ctx, mic);
        // THEN
        assertNotNull(handler, "makeInstance should return a non‑null handler");
        assertTrue(handler instanceof NOPModelHandler, "Returned object must be a NOPModelHandler");
        // Verify that the internal context stored in the handler equals the supplied mock
        Context internalCtx = extractContext(handler);
        assertSame(ctx, internalCtx, "Handler's internal context should be the same instance passed to makeInstance");
    }

    @Test
    void makeInstance_nullContext_throwsNPE() {
        // GIVEN
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> NOPModelHandler.makeInstance(null, mic), "Passing a null Context should result in NullPointerException");
    }

    @Test
    void makeInstance_ignoresDifferentModelInterpretationContext() {
        // GIVEN
        ModelInterpretationContext mic1 = new ModelInterpretationContext(mockContext);
        ModelInterpretationContext mic2 = new ModelInterpretationContext(mockContext);
        // WHEN
        NOPModelHandler handler1 = NOPModelHandler.makeInstance(mockContext, mic1);
        NOPModelHandler handler2 = NOPModelHandler.makeInstance(mockContext, mic2);
        // THEN
        assertNotNull(handler1);
        assertNotNull(handler2);
        assertNotSame(handler1, handler2, "Each call should produce a new handler instance");
        assertTrue(handler1 instanceof NOPModelHandler);
        assertTrue(handler2 instanceof NOPModelHandler);
    }
}
