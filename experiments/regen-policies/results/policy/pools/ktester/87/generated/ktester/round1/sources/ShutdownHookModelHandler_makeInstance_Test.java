package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ShutdownHookModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ShutdownHookModelHandler_makeInstance_Test {

    @Mock
    Context // mocked Context used for all tests
    mockContext;

    // will be created per test
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Build a fresh ModelInterpretationContext for each test using the mocked Context.
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        // MockitoExtension already resets @Mock fields after each test,
        // but we clear the reference for clarity.
        mic = null;
    }

    /**
     * Supplies the argument combinations for the null‑argument test.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> nullArgumentProvider() {
        // A mock ModelInterpretationContext for the case where only the Context is null.
        ModelInterpretationContext mockMic = org.mockito.Mockito.mock(ModelInterpretationContext.class);
        return Stream.of(// both parameters null
        org.junit.jupiter.params.provider.Arguments.of(null, null, "both parameters are null"), // context null, mic non‑null
        org.junit.jupiter.params.provider.Arguments.of(null, mockMic, "Context is null while ModelInterpretationContext is non‑null"));
    }

    @Test
    void makeInstance_returnsShutdownHookModelHandlerInstance() {
        // GIVEN – a valid Context (mocked) and a ModelInterpretationContext (already prepared)
        // WHEN – the static factory method is invoked
        ModelHandlerBase result = ShutdownHookModelHandler.makeInstance(mockContext, mic);
        // THEN – a non‑null instance of ShutdownHookModelHandler is returned
        assertNotNull(result, "makeInstance should not return null");
        assertTrue(result instanceof ShutdownHookModelHandler, "Returned instance should be of type ShutdownHookModelHandler");
    }

    /**
     * Parameterized test covering the two null‑argument scenarios described in the JSON test cases.
     *
     * <p>Each {@link Arguments} entry contains:
     * <ul>
     *   <li>the {@code Context} argument (may be {@code null})</li>
     *   <li>the {@code ModelInterpretationContext} argument (may be {@code null})</li>
     *   <li>a description used in the test name for readability</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("nullArgumentProvider")
    void makeInstance_nullArguments_throwsNullPointerException(Context ctx, ModelInterpretationContext providedMic, String description) {
        // WHEN / THEN – invoking makeInstance with a null Context should result in NPE.
        // The constructor of ShutdownHookModelHandler does not guard against null,
        // therefore a NullPointerException is expected.
        assertThrows(NullPointerException.class, () -> ShutdownHookModelHandler.makeInstance(ctx, providedMic), "Expected NullPointerException when " + description);
    }
}
