package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.SerializeModelModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Spy;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
// <-- added
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class SerializeModelModelHandler_makeInstance_Test {

    @Mock
    Context // Mockito will create a mock for Context
    mockContext;

    private ModelInterpretationContext mic;

    /**
     * Minimal concrete subclass of {@link Context}. In the real Logback codebase
     * {@code Context} is an interface; {@link ContextBase} is a simple concrete
     * implementation we can extend for the purpose of this unit test.
     */
    private static class CustomContext extends ContextBase {
        // No additional behaviour required for the test.
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default we use a non‑null ModelInterpretationContext that wraps the mock Context.
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        mic = null;
    }

    private static Stream<Arguments> provideParametersForFactory() {
        // Create a simple concrete Context implementation for the non‑null case.
        Context simpleContext = new ContextBase();
        // Cast null to Context to disambiguate the ModelInterpretationContext constructor.
        ModelInterpretationContext micWithNullContext = new ModelInterpretationContext((Context) null);
        return Stream.of(// Normal case – both non‑null
        Arguments.of(simpleContext, micWithNullContext), // Null context, non‑null mic (mic still wraps a null Context)
        Arguments.of(null, micWithNullContext), // Non‑null context, null mic
        Arguments.of(simpleContext, null), // Both null
        Arguments.of(null, null));
    }

    @Test
    void makeInstance_returnsSerializeModelModelHandler() {
        // GIVEN – the mock Context and a ModelInterpretationContext are already set up in @BeforeEach
        // WHEN
        ModelHandlerBase handler = SerializeModelModelHandler.makeInstance(mockContext, mic);
        // THEN
        assertNotNull(handler, "makeInstance should not return null");
        assertTrue(handler instanceof SerializeModelModelHandler, "makeInstance should return an instance of SerializeModelModelHandler");
    }

    /* --------------------------------------------------------------
     *  Normal and Null‑parameter cases (parameterized)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => context={0}, mic={1}")
    @MethodSource("provideParametersForFactory")
    void makeInstance_variousParameters_returnsHandler(Object contextObj, ModelInterpretationContext micParam) {
        // GIVEN
        // may be null – cast is safe for the test data
        Context ctx = (Context) contextObj;
        // WHEN
        ModelHandlerBase handler = SerializeModelModelHandler.makeInstance(ctx, micParam);
        // THEN
        assertNotNull(handler, "Factory must never return null");
        assertTrue(handler instanceof SerializeModelModelHandler, "Factory must return an instance of SerializeModelModelHandler");
    }

    /* --------------------------------------------------------------
     *  Instance uniqueness – two successive calls must yield distinct objects
     * -------------------------------------------------------------- */
    @Test
    void makeInstance_twoCalls_returnDistinctInstances() {
        // GIVEN
        Context ctx = mockContext;
        // WHEN
        ModelHandlerBase first = SerializeModelModelHandler.makeInstance(ctx, mic);
        ModelHandlerBase second = SerializeModelModelHandler.makeInstance(ctx, mic);
        // THEN
        assertNotSame(first, second, "Each call should produce a new handler instance");
    }

    /* --------------------------------------------------------------
     *  Mic Ignored – verify that the spy receives no interaction
     * -------------------------------------------------------------- */
    @Test
    void makeInstance_doesNotInteractWithModelInterpretationContext() {
        // GIVEN
        ModelInterpretationContext spyMic = spy(new ModelInterpretationContext(mockContext));
        // WHEN
        ModelHandlerBase handler = SerializeModelModelHandler.makeInstance(mockContext, spyMic);
        // THEN
        assertNotNull(handler);
        // Verify that the spy was never touched
        verifyNoInteractions(spyMic);
    }

    /* --------------------------------------------------------------
     *  Custom Context subclass – ensure the factory accepts any Context impl
     * -------------------------------------------------------------- */
    @Test
    void makeInstance_withCustomContextSubclass_returnsHandler() {
        // GIVEN
        Context customContext = new CustomContext();
        // WHEN
        ModelHandlerBase handler = SerializeModelModelHandler.makeInstance(customContext, mic);
        // THEN
        assertNotNull(handler);
        assertTrue(handler instanceof SerializeModelModelHandler, "Handler should be created even with a custom Context subclass");
    }

    /* --------------------------------------------------------------
     *  Additional null‑parameter uniqueness test (both arguments null)
     * -------------------------------------------------------------- */
    @Test
    void makeInstance_bothNull_twoCalls_returnDistinctInstances() {
        // WHEN
        ModelHandlerBase first = SerializeModelModelHandler.makeInstance(null, null);
        ModelHandlerBase second = SerializeModelModelHandler.makeInstance(null, null);
        // THEN
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second, "Even when both arguments are null, each call must produce a distinct instance");
    }
}
