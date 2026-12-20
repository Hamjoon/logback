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
import java.util.stream.Stream;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class SerializeModelModelHandler_makeInstance_Test {

    // -----------------------------------------------------------------------
    @Mock
    Context // injected by Mockito
    mockContext;

    // created in @BeforeEach
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // The ModelInterpretationContext requires a real Context instance.
        // Using the mocked Context is sufficient because the constructor does not
        // invoke any behaviour on the Context object.
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the per‑test state
        mic = null;
    }

    /**
     * Supplies argument combinations where one of the parameters is {@code null}.
     *
     * @return a stream of arguments: Context, ModelInterpretationContext, expected exception class
     */
    private static Stream<Arguments> nullArgumentProvider() {
        // Create a dummy Context using Mockito; this mock satisfies all abstract
        // methods of the Context interface without needing a concrete implementation.
        Context dummyContext = Mockito.mock(Context.class);
        ModelInterpretationContext dummyMic = new ModelInterpretationContext(dummyContext);
        return Stream.of(// case 1: null Context, non‑null mic -> expect NPE
        Arguments.of(null, dummyMic, NullPointerException.class), // case 2: non‑null Context, null mic -> expect NPE
        Arguments.of(dummyContext, null, NullPointerException.class));
    }

    // -----------------------------------------------------------------------
    @Test
    void makeInstance_returnsSerializeModelModelHandler() {
        // GIVEN – the mock context and a ModelInterpretationContext are prepared
        // (already done in @BeforeEach)
        // WHEN – the factory method is invoked
        ModelHandlerBase handler = SerializeModelModelHandler.makeInstance(mockContext, mic);
        // THEN – a non‑null instance of SerializeModelModelHandler is returned
        assertNotNull(handler, "makeInstance should not return null");
        assertTrue(handler instanceof SerializeModelModelHandler, "makeInstance should return an instance of SerializeModelModelHandler");
    }

    /**
     * Parameterized test that verifies {@code makeInstance} throws a
     * {@link NullPointerException} when either argument is {@code null}.
     *
     * The expected behaviour is inferred from the specification that the
     * constructor of {@link SerializeModelModelHandler} requires a non‑null
     * {@link Context}, and that a {@code null} {@link ModelInterpretationContext}
     * should be rejected as well.
     */
    @ParameterizedTest(name = "{index} => context={0}, mic={1}, expected={2}")
    @MethodSource("nullArgumentProvider")
    void makeInstance_throwsNullPointerException_whenArgumentsAreNull(Context context, ModelInterpretationContext mic, Class<? extends Throwable> expectedException) {
        // WHEN / THEN – invoking the method with invalid arguments should throw NPE
        assertThrows(expectedException, () -> SerializeModelModelHandler.makeInstance(context, mic), "Expected makeInstance to throw " + expectedException.getSimpleName() + " for null arguments");
    }
}
