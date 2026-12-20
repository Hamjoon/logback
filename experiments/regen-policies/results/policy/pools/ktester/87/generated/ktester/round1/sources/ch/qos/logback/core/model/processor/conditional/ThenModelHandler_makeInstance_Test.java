package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;

/**
 * Unit tests for {@link ThenModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
@ExtendWith(MockitoExtension.class)
// class ThenModelHandler_makeInstance_Test extends ModelHandlerBase {

    @Mock
    Context mockContext; // Mockito will provide a mock Context

    /**
     * Simple concrete implementation of {@link Context} used for custom‑type tests.
     */
    static class CustomContext extends ContextBase {

        private final String name;

        CustomContext(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }
        // Other methods are inherited from ContextBase.
    }

    /**
     * Minimal stub for {@link ModelInterpretationContext}.
     */
    static class StubModelInterpretationContext extends ModelInterpretationContext {

        StubModelInterpretationContext(Context ctx) {
            super(ctx);
        }
    }

    /**
     * Test data for the primary “makeInstance” group.
     */
    private static Stream<Arguments> makeInstanceProvider() {
        return Stream.of(
                Arguments.of("ctx-1", new StubModelInterpretationContext((Context) null), false),
                Arguments.of(null, null, false),
                Arguments.of("ctx-2", null, false)
        );
    }

    /**
     * Test data for the additional “makeInstance_additional” group.
     */
    private static Stream<Arguments> makeInstanceAdditionalProvider() {
        return Stream.of(
                Arguments.of(null, new StubModelInterpretationContext((Context) null), false),
                Arguments.of("ctx-A", new StubModelInterpretationContext((Context) null), true),
                Arguments.of(new CustomContext("custom-1"), new StubModelInterpretationContext((Context) null), false),
                Arguments.of("ctx-B", new StubModelInterpretationContext((Context) null), false)
        );
    }

    @Test
    void makeInstance_returnsThenModelHandlerInstance() {
        // GIVEN
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        // WHEN
        ModelHandlerBase result = ThenModelHandler.makeInstance(mockContext, mic);
        // THEN
        assertNotNull(result, "makeInstance should not return null");
        assertTrue(result instanceof ThenModelHandler,
                "Returned instance should be of type ThenModelHandler");
    }

    @Test
    void makeInstance_ignoresModelInterpretationContextArgument() {
        // GIVEN
        ModelInterpretationContext mic = null; // deliberately null to prove it is ignored
        // WHEN / THEN
        ModelHandlerBase result = ThenModelHandler.makeInstance(mockContext, mic);
        assertNotNull(result, "makeInstance should handle a null ModelInterpretationContext");
        assertTrue(result instanceof ThenModelHandler,
                "Returned instance should still be of type ThenModelHandler even when MIC is null");
    }

    @Test
    void makeInstance_withNullContext_throwsNullPointerException() {
        // GIVEN
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> ThenModelHandler.makeInstance(null, mic),
                "Passing a null Context should result in NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] context={0}, mic={1}")
    @MethodSource("makeInstanceProvider")
    void makeInstance_variousInputs(Object ctxObj,
                                   ModelInterpretationContext mic,
                                   boolean ignore) throws Exception {
        // GIVEN
        Context suppliedContext;
        if (ctxObj instanceof String) {
            suppliedContext = mockContext;
        } else {
            suppliedContext = (Context) ctxObj;
        }
        // WHEN
        ModelHandlerBase result = ThenModelHandler.makeInstance(suppliedContext, mic);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof ThenModelHandler);
        Field ctxField = ThenModelHandler.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        Object storedContext = ctxField.get(result);
        assertSame(suppliedContext, storedContext,
                "Handler should store exactly the supplied Context instance");
    }

    @ParameterizedTest(name = "[{index}] context={0}, mic={1}, repeat={2}")
    @MethodSource("makeInstanceAdditionalProvider")
    void makeInstance_additionalScenarios(Object ctxObj,
                                          ModelInterpretationContext mic,
                                          boolean repeat) throws Exception {
        // GIVEN
        Context suppliedContext;
        if (ctxObj instanceof String) {
            suppliedContext = mockContext;
        } else {
            suppliedContext = (Context) ctxObj;
        }

        // WHEN / THEN
        if (repeat) {
            // Verify two separate calls produce distinct objects
            ModelHandlerBase first = ThenModelHandler.makeInstance(suppliedContext, mic);
            ModelHandlerBase second = ThenModelHandler.makeInstance(suppliedContext, mic);
            assertNotSame(first, second, "Each call must create a new ThenModelHandler instance");
            Field ctxField = ThenModelHandler.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            assertSame(suppliedContext, ctxField.get(first), "First instance should store the supplied Context");
            assertSame(suppliedContext, ctxField.get(second), "Second instance should store the supplied Context");
        } else {
            ModelHandlerBase result = ThenModelHandler.makeInstance(suppliedContext, mic);
            assertNotNull(result);
            assertTrue(result instanceof ThenModelHandler);
            Field ctxField = ThenModelHandler.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            Object storedContext = ctxField.get(result);
            assertSame(suppliedContext, storedContext,
                    "Handler should store exactly the supplied Context instance");

            // Additional verification for the case that checks no MIC field is kept
            if ("ctx-B".equals(ctxObj)) {
                boolean icFieldFound = false;
                Class<?> cls = result.getClass();
                while (cls != null) {
                    for (Field f : cls.getDeclaredFields()) {
                        if (f.getName().toLowerCase().contains("ic")) {
                            icFieldFound = true;
                            break;
                        }
                    }
                    cls = cls.getSuperclass();
                }
                assertFalse(icFieldFound,
                        "Handler should not retain a field referencing ModelInterpretationContext");
            }
        }
    }

    @Test
    void makeInstance_withNullContext_returnsInstance() throws Exception {
        // GIVEN
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        // WHEN
        ModelHandlerBase result = ThenModelHandler.makeInstance(null, mic);
        // THEN
        assertNotNull(result, "Factory must return an instance even when Context is null");
        assertTrue(result instanceof ThenModelHandler);
        Field ctxField = ThenModelHandler.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        assertNull(ctxField.get(result), "Handler's internal context field should be null");
    }

    /* --------------------------------------------------------------------- */
    /* Implementations of abstract methods from ModelHandlerBase (no‑op).   */
    /* --------------------------------------------------------------------- */

//     @Override
//     public void start() {
//         // No‑op for the simplified test implementation.
//     }

//     @Override
//     public void stop() {
//         // No‑op for the simplified test implementation.
//     }

//     @Override
//     public void handleStart() {
//         // No‑op for the simplified test implementation.
//     }

//     @Override
//     public void handleEnd() {
//         // No‑op for the simplified test implementation.
//     }
}