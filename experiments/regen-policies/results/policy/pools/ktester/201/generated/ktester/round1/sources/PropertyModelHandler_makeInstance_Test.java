package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class PropertyModelHandler_makeInstance_Test {

    @Mock
    Context // mock of the required Context
    mockContext;

    // real instance – its internal state is not used by makeInstance
    ModelInterpretationContext mic;

    @Mock
    ModelInterpretationContext // first mock ModelInterpretationContext
    mockIcA;

    @Mock
    ModelInterpretationContext // second mock ModelInterpretationContext
    mockIcB;

    @BeforeEach
    void setupBeforeEach() {
        // The real ModelInterpretationContext constructor only needs a Context.
        // Re‑use the mocked Context – the internal state is irrelevant for makeInstance.
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Helper that extracts the private/protected {@code context} field from a handler
     * using reflection.
     */
    private static Context extractContextFromHandler(ModelHandlerBase handler) {
        Class<?> cls = handler.getClass();
        while (cls != null) {
            try {
                Field ctxField = cls.getDeclaredField("context");
                ctxField.setAccessible(true);
                return (Context) ctxField.get(handler);
            } catch (NoSuchFieldException e) {
                // try the superclass
                cls = cls.getSuperclass();
            } catch (IllegalAccessException e) {
                throw new RuntimeException("Unable to access 'context' field via reflection", e);
            }
        }
        throw new RuntimeException("Unable to find 'context' field via reflection");
    }

    /**
     * Supplies combinations of Context and different ModelInterpretationContext mocks
     * for the parameterized test above.
     */
    private static Stream<Arguments> differentIcProvider() {
        // Create fresh mocks for the static method source.
        Context mockCtx = org.mockito.Mockito.mock(Context.class);
        ModelInterpretationContext icA = org.mockito.Mockito.mock(ModelInterpretationContext.class);
        ModelInterpretationContext icB = org.mockito.Mockito.mock(ModelInterpretationContext.class);
        return Stream.of(Arguments.of(mockCtx, icA), Arguments.of(mockCtx, icB));
    }

    @Test
    void makeInstance_returnsPropertyModelHandlerInstance() {
        // GIVEN – the mock Context and a ModelInterpretationContext are already prepared in @BeforeEach
        // WHEN
        ModelHandlerBase handler = PropertyModelHandler.makeInstance(mockContext, mic);
        // THEN
        assertNotNull(handler, "The handler returned by makeInstance should not be null");
        assertTrue(handler instanceof PropertyModelHandler, "makeInstance should return an instance of PropertyModelHandler");
    }

    /* -------------------------------------------------------------
     *  Test group: makeInstance - normal behavior
     * ------------------------------------------------------------- */
    @Test
    void makeInstance_normalBehavior_returnsHandlerWithSuppliedContext() {
        // GIVEN – a non‑null Context and a non‑null ModelInterpretationContext (mic)
        // WHEN
        ModelHandlerBase handler = PropertyModelHandler.makeInstance(mockContext, mic);
        // THEN
        assertNotNull(handler, "makeInstance must not return null");
        assertTrue(handler instanceof PropertyModelHandler, "Returned instance should be of type PropertyModelHandler");
        Context storedCtx = extractContextFromHandler(handler);
        assertSame(mockContext, storedCtx, "The handler must keep the exact Context reference that was supplied");
    }

    /* -------------------------------------------------------------
     *  Test group: makeInstance - null context
     * ------------------------------------------------------------- */
    @Test
    void makeInstance_nullContext_returnsHandlerWithNullContext() {
        // GIVEN – null Context, non‑null ModelInterpretationContext
        // WHEN
        ModelHandlerBase handler = PropertyModelHandler.makeInstance(null, mic);
        // THEN
        assertNotNull(handler, "Handler should still be created when Context is null");
        assertTrue(handler instanceof PropertyModelHandler, "Returned instance must still be PropertyModelHandler");
        Context storedCtx = extractContextFromHandler(handler);
        assertNull(storedCtx, "When the supplied Context is null the handler must store null");
    }

    /* -------------------------------------------------------------
     *  Test group: makeInstance - null interpretation context
     * ------------------------------------------------------------- */
    @Test
    void makeInstance_nullInterpretationContext_ignoresIcAndKeepsContext() {
        // GIVEN – non‑null Context, null ModelInterpretationContext
        // WHEN
        ModelHandlerBase handler = PropertyModelHandler.makeInstance(mockContext, null);
        // THEN
        assertNotNull(handler, "Handler must be created even if ic is null");
        assertTrue(handler instanceof PropertyModelHandler, "Returned instance should be PropertyModelHandler");
        Context storedCtx = extractContextFromHandler(handler);
        assertSame(mockContext, storedCtx, "The supplied non‑null Context must be retained regardless of ic being null");
    }

    /* -------------------------------------------------------------
     *  Test group: makeInstance - both arguments null
     * ------------------------------------------------------------- */
    @Test
    void makeInstance_bothArgumentsNull_returnsHandlerWithNullContext() {
        // GIVEN – both arguments are null
        // WHEN
        ModelHandlerBase handler = PropertyModelHandler.makeInstance(null, null);
        // THEN
        assertNotNull(handler, "Handler should still be instantiated when both arguments are null");
        assertTrue(handler instanceof PropertyModelHandler, "Returned instance must be PropertyModelHandler");
        Context storedCtx = extractContextFromHandler(handler);
        assertNull(storedCtx, "Handler's internal context reference must be null when supplied Context is null");
    }

    /* -------------------------------------------------------------
     *  Test group: makeInstance - different ic instances
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] ic = {0}")
    @MethodSource("differentIcProvider")
    void makeInstance_differentIcInstances_ignoresIc(Context ctx, ModelInterpretationContext ic) {
        // GIVEN – a (possibly null) Context and a varying ModelInterpretationContext
        // WHEN
        ModelHandlerBase handler = PropertyModelHandler.makeInstance(ctx, ic);
        // THEN
        assertNotNull(handler, "Handler must be created");
        assertTrue(handler instanceof PropertyModelHandler, "Returned instance should be PropertyModelHandler");
        Context storedCtx = extractContextFromHandler(handler);
        assertSame(ctx, storedCtx, "Regardless of the ic instance, the stored Context must be the one supplied");
    }
}
