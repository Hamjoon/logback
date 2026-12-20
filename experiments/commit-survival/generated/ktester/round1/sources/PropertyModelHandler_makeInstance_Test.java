package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PropertyModelHandler_makeInstance_Test {

    @Mock
    Context // mocked Context dependency
    mockContext;

    // will be created per test
    ModelInterpretationContext mic;

    @Mock
    ModelInterpretationContext // generic mocked MIC
    mockInterpretationContext;

    // a MIC mock that throws on any method call – used to verify that makeInstance never touches it
    ModelInterpretationContext throwingMic;

    @BeforeEach
    void setupBeforeEach() {
        // By default we use a real ModelInterpretationContext that wraps the mocked Context.
        mic = new ModelInterpretationContext(mockContext);
        // Prepare the "throwing" MIC mock
        throwingMic = Mockito.mock(ModelInterpretationContext.class, invocation -> {
            throw new RuntimeException("Unexpected interaction with ModelInterpretationContext");
        });
    }

    /**
     * Helper that extracts the internal {@code Context} reference from a handler instance
     * using reflection. The field is named {@code context} in the superclass
     * {@link ModelHandlerBase}.
     */
    private static Context extractContextFromHandler(ModelHandlerBase handler) {
        try {
            Field f = ModelHandlerBase.class.getDeclaredField("context");
            f.setAccessible(true);
            return (Context) f.get(handler);
        } catch (NoSuchFieldException e) {
            // If the field is declared directly in PropertyModelHandler, try there as well
            try {
                Field f = PropertyModelHandler.class.getDeclaredField("context");
                f.setAccessible(true);
                return (Context) f.get(handler);
            } catch (Exception ex) {
                throw new AssertionError("Unable to locate 'context' field via reflection", ex);
            }
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access 'context' field via reflection", e);
        }
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> provideMakeInstanceArguments() {
        // Create fresh mocks for the argument combinations
        Context mockCtx = Mockito.mock(Context.class);
        ModelInterpretationContext mockMIC = Mockito.mock(ModelInterpretationContext.class);
        return Stream.of(// standard case: both non‑null
        Arguments.of("mockContext", "mockInterpretationContext", mockCtx, mockMIC, "standard non‑null case"), // context null, ic non‑null
        Arguments.of("null", "mockInterpretationContext", null, mockMIC, "null Context, valid MIC"), // context non‑null, ic null
        Arguments.of("mockContext", "null", mockCtx, null, "valid Context, null MIC"), // both null
        Arguments.of("null", "null", null, null, "both arguments null"));
    }

    @Test
    void makeInstance_returnsNonNullPropertyModelHandler() {
        // GIVEN – the mocked Context and a fresh ModelInterpretationContext (already set up)
        // WHEN
        ModelHandlerBase handler = PropertyModelHandler.makeInstance(mockContext, mic);
        // THEN
        assertNotNull(handler, "makeInstance should not return null");
        assertTrue(handler instanceof PropertyModelHandler, "makeInstance should return an instance of PropertyModelHandler");
    }

    @ParameterizedTest(name = "makeInstance({0}, {1}) – {4}")
    @MethodSource("provideMakeInstanceArguments")
    void makeInstance_variousNullCombinations(String ctxLabel, String icLabel, Context suppliedContext, ModelInterpretationContext suppliedIC, String description) {
        // WHEN
        ModelHandlerBase handler = PropertyModelHandler.makeInstance(suppliedContext, suppliedIC);
        // THEN – handler must be created and store the exact Context reference (or null)
        assertNotNull(handler, "Handler must not be null");
        assertTrue(handler instanceof PropertyModelHandler, "Handler should be an instance of PropertyModelHandler");
        Context extracted = extractContextFromHandler(handler);
        assertSame(suppliedContext, extracted, "Internal context reference should match the supplied one");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void makeInstance_returnType_isExactPropertyModelHandler() {
        // GIVEN
        Context validContext = new ContextBase();
        // WHEN
        ModelHandlerBase handler = PropertyModelHandler.makeInstance(validContext, null);
        // THEN
        assertEquals(PropertyModelHandler.class, handler.getClass(), "The runtime class must be exactly PropertyModelHandler");
    }

    @Test
    void makeInstance_returnType_whenContextIsNull() {
        // WHEN
        ModelHandlerBase handler = PropertyModelHandler.makeInstance(null, mockInterpretationContext);
        // THEN
        assertEquals(PropertyModelHandler.class, handler.getClass(), "Even with a null Context, the returned object's class must be PropertyModelHandler");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void makeInstance_instanceUniqueness_twoCallsProduceDistinctObjects() {
        // GIVEN
        Context ctx = mockContext;
        // WHEN
        ModelHandlerBase first = PropertyModelHandler.makeInstance(ctx, mockInterpretationContext);
        ModelHandlerBase second = PropertyModelHandler.makeInstance(ctx, mockInterpretationContext);
        // THEN
        assertNotSame(first, second, "Two invocations must return distinct handler instances");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void makeInstance_contextReference_customSubclass() {
        // GIVEN
        // ContextBase is a concrete subclass
        Context customSubclass = new ContextBase();
        // WHEN
        ModelHandlerBase handler = PropertyModelHandler.makeInstance(customSubclass, null);
        // THEN
        Context extracted = extractContextFromHandler(handler);
        assertSame(customSubclass, extracted, "Handler must store the exact custom Context subclass instance");
    }

    @Test
    void makeInstance_contextReference_spyContext_NoInteractionDuringConstruction() {
        // GIVEN
        Context real = new ContextBase();
        Context spyContext = Mockito.spy(real);
        // WHEN
        ModelHandlerBase handler = PropertyModelHandler.makeInstance(spyContext, null);
        // THEN
        Context extracted = extractContextFromHandler(handler);
        assertSame(spyContext, extracted, "Handler must keep the same spy reference");
        // Verify that the constructor did not call any method on the spy
        Mockito.verifyNoInteractions(spyContext);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void makeInstance_ignoreInterpretationContext_noInteraction() {
        // GIVEN – a MIC mock that throws on any method call
        ModelInterpretationContext aggressiveMock = Mockito.mock(ModelInterpretationContext.class, invocation -> {
            throw new RuntimeException("Should not be called");
        });
        // WHEN – should not throw despite the aggressive mock
        ModelHandlerBase handler = PropertyModelHandler.makeInstance(mockContext, aggressiveMock);
        // THEN – handler is created and no interaction with the MIC occurred
        assertNotNull(handler, "Handler must be created even when MIC is hostile");
        assertTrue(handler instanceof PropertyModelHandler);
        // Verify zero interactions with the supplied MIC
        Mockito.verifyNoInteractions(aggressiveMock);
    }
}
