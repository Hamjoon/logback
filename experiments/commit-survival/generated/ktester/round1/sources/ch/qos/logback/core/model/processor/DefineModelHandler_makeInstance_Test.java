package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class DefineModelHandler_makeInstance_Test {

    @Mock
    Context // mocked Context dependency
    mockContext;

    // real instance, needs a Context
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise ModelInterpretationContext with the mocked Context for the generic tests.
        mic = new ModelInterpretationContext(mockContext);
    }

    private static Stream<Arguments> provideMakeInstanceParameters() {
        // Case 1 – valid ContextBase, real ModelInterpretationContext
        ContextBase realContext = new ContextBase();
        ModelInterpretationContext realMic = new ModelInterpretationContext(realContext);
        // Case 2 – both parameters null
        return Stream.of(arguments("Valid Context: handler should retain the supplied Context instance", realContext, realMic, true), arguments("Null Context: handler should still be created without throwing", null, null, false));
    }

    /**
     * Walks up the class hierarchy to locate a field named {@code context}.
     *
     * @param clazz the concrete class of the handler
     * @return the {@link Field} object representing the {@code context} field
     * @throws NoSuchFieldException if the field cannot be found in the hierarchy
     */
    private static Field findContextField(Class<?> clazz) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField("context");
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field 'context' not found in class hierarchy of " + clazz.getName());
    }

    @Test
    void makeInstance_returnsNonNullDefineModelHandler() {
        // GIVEN – mockContext and mic are already prepared in @BeforeEach
        // WHEN
        DefineModelHandler handler = DefineModelHandler.makeInstance(mockContext, mic);
        // THEN
        assertNotNull(handler, "makeInstance should not return null");
        assertTrue(handler instanceof DefineModelHandler, "Returned object should be an instance of DefineModelHandler");
    }

    /* --------------------------------------------------------------
     *  Parameterised tests for the first two JSON cases:
     *  1) valid Context – internal reference must match
     *  2) null Context – instance should still be created
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideMakeInstanceParameters")
    void makeInstance_variousInputs(String description, Context suppliedContext, ModelInterpretationContext suppliedMic, boolean expectContextMatch) throws Exception {
        // WHEN
        DefineModelHandler handler = DefineModelHandler.makeInstance(suppliedContext, suppliedMic);
        // THEN – a non‑null handler must always be returned
        assertNotNull(handler, "makeInstance should never return null");
        // If a non‑null Context was supplied we verify that the handler keeps a reference
        // to the exact same object. The field lives somewhere in the inheritance hierarchy
        // (normally in ContextAwareBase), therefore we obtain it via reflection by walking
        // up the class chain until we find a field named "context".
        if (expectContextMatch) {
            Field ctxField = findContextField(handler.getClass());
            ctxField.setAccessible(true);
            Object internalContext = ctxField.get(handler);
            assertSame(suppliedContext, internalContext, "The handler's internal context should be the same instance that was passed to makeInstance");
        }
    }

    /* --------------------------------------------------------------
     *  Test for the third JSON case – successive calls must return
     *  distinct objects.
     * -------------------------------------------------------------- */
    @Test
    void makeInstance_multipleCallsReturnDistinctObjects() {
        // GIVEN – a real Context and a mocked ModelInterpretationContext
        ContextBase ctx = new ContextBase();
        ModelInterpretationContext mockedMic = mock(ModelInterpretationContext.class);
        // WHEN – invoke the factory twice with identical arguments
        DefineModelHandler first = DefineModelHandler.makeInstance(ctx, mockedMic);
        DefineModelHandler second = DefineModelHandler.makeInstance(ctx, mockedMic);
        // THEN – the two instances must be different objects
        assertNotNull(first, "First handler instance should not be null");
        assertNotNull(second, "Second handler instance should not be null");
        assertNotSame(first, second, "Each call to makeInstance should produce a new DefineModelHandler");
    }
}
