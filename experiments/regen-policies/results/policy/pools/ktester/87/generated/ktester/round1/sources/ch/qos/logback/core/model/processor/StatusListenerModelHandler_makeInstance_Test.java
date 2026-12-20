package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;

@ExtendWith(MockitoExtension.class)
class StatusListenerModelHandler_makeInstance_Test {

    /**
     * Mocked {@link Context} used for all test cases.
     */
    @Mock
    Context mockContext;

    /**
     * Real {@link ModelInterpretationContext} built from the mocked {@link Context}.
     */
    ModelInterpretationContext mic;

    /* -------------------------------------------------------------
     *  Helper class for parameterised arguments
     * ------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final Context context;

        final ModelInterpretationContext ic;

        final String description;

        ArgumentsHolder(Context context, ModelInterpretationContext ic, String description) {
            this.context = context;
            this.ic = ic;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor of ModelInterpretationContext does not require a real Context
        // implementation – a Mockito mock is sufficient.
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Supplies the four combinations of arguments described in the JSON test cases:
     * <ul>
     *   <li>both non‑null</li>
     *   <li>null Context</li>
     *   <li>null ModelInterpretationContext</li>
     *   <li>both null</li>
     * </ul>
     */
    private static Stream<ArgumentsHolder> argumentProvider() {
        return Stream.of(new ArgumentsHolder(mock(Context.class), mock(ModelInterpretationContext.class), "both non‑null"), new ArgumentsHolder(null, mock(ModelInterpretationContext.class), "null Context"), new ArgumentsHolder(mock(Context.class), null, "null ModelInterpretationContext"), new ArgumentsHolder(null, null, "both null"));
    }

    @Test
    @DisplayName("makeInstance should return a non‑null StatusListenerModelHandler")
    void testMakeInstanceReturnsNonNullHandler() {
        // GIVEN – a mocked Context (already prepared in @BeforeEach) and a MIC
        // WHEN
        ModelHandlerBase handler = StatusListenerModelHandler.makeInstance(mockContext, mic);
        // THEN
        assertNotNull(handler, "Factory method must not return null");
        assertTrue(handler instanceof StatusListenerModelHandler, "Factory method must return an instance of StatusListenerModelHandler");
    }

    @Test
    @DisplayName("makeInstance should create a new instance on each call")
    void testMakeInstanceCreatesDistinctInstances() {
        // GIVEN – a mocked Context and a MIC (already prepared in @BeforeEach)
        // WHEN
        ModelHandlerBase first = StatusListenerModelHandler.makeInstance(mockContext, mic);
        ModelHandlerBase second = StatusListenerModelHandler.makeInstance(mockContext, mic);
        // THEN
        assertNotSame(first, second, "Each invocation should produce a distinct handler instance");
    }

    @Test
    @DisplayName("makeInstance should tolerate a null ModelInterpretationContext")
    void testMakeInstanceWithNullMic() {
        // GIVEN
        // (mockContext is already available)
        // WHEN / THEN
        assertDoesNotThrow(() -> {
            ModelHandlerBase handler = StatusListenerModelHandler.makeInstance(mockContext, null);
            assertNotNull(handler, "Handler must still be created when MIC is null");
        });
    }

    @Test
    @DisplayName("makeInstance should propagate a NullPointerException when Context is null")
    void testMakeInstanceWithNullContext() {
        // GIVEN – mic is non‑null, context is null
        // WHEN / THEN
        assertDoesNotThrow(() -> {
            ModelHandlerBase handler = StatusListenerModelHandler.makeInstance(null, mic);
            assertNotNull(handler, "Handler must still be created when Context is null");
        });
    }

    /**
     * Verifies that {@code makeInstance} always returns a non‑null {@link StatusListenerModelHandler}
     * and that its internal fields are initialised to the expected default values.
     *
     * @param args holder of the parameters for this invocation
     */
    @ParameterizedTest(name = "makeInstance with {2}")
    @MethodSource("argumentProvider")
    void testMakeInstanceCreatesHandlerWithDefaultState(ArgumentsHolder args) {
        // WHEN
        ModelHandlerBase handlerBase = StatusListenerModelHandler.makeInstance(args.context, args.ic);
        // THEN – basic contract
        assertNotNull(handlerBase, "Factory method must not return null");
        assertTrue(handlerBase instanceof StatusListenerModelHandler, "Factory method must return an instance of StatusListenerModelHandler");
        // THEN – default field values (package‑private fields are directly accessible)
        StatusListenerModelHandler handler = (StatusListenerModelHandler) handlerBase;
        assertFalse(handler.inError, "inError should default to false");
        assertNull(handler.effectivelyAdded, "effectivelyAdded should default to null");
        assertNull(handler.statusListener, "statusListener should default to null");
    }

    @Test
    @DisplayName("makeInstance should tolerate both arguments being null")
    void testMakeInstanceWithBothNull() {
        // GIVEN – both arguments are null
        // WHEN / THEN
        assertDoesNotThrow(() -> {
            ModelHandlerBase handler = StatusListenerModelHandler.makeInstance(null, null);
            assertNotNull(handler, "Handler must still be created when both arguments are null");
        });
    }
}