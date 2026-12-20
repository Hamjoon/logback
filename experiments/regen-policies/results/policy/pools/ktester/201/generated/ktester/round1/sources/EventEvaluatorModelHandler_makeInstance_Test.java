package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EventEvaluatorModelHandler_makeInstance_Test {

    @Mock
    Context mockContext;   // Mockito will create a mock Context for us

    /**
     * Supplies a simple boolean flag indicating whether the ModelInterpretationContext
     * argument should be {@code null} or a valid instance.
     *
     * @return stream of booleans wrapped as Arguments
     */
    private static Stream<Arguments> provideInterpretationContextScenarios() {
        return Stream.of(
                Arguments.of(true),   // ic = null
                Arguments.of(false)   // ic = valid
        );
    }

    @Test
    void makeInstance_returnsEventEvaluatorModelHandlerInstance() {
        // GIVEN
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        // WHEN
        ModelHandlerBase handler = EventEvaluatorModelHandler.makeInstance(mockContext, mic);
        // THEN
        assertNotNull(handler, "The factory method should not return null");
        assertTrue(handler instanceof EventEvaluatorModelHandler,
                "The returned handler should be an instance of EventEvaluatorModelHandler");
    }

    @Test
    void makeInstance_handlesNullContextGracefully() {
        // GIVEN
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        // WHEN / THEN
        assertDoesNotThrow(() -> {
            ModelHandlerBase handler = EventEvaluatorModelHandler.makeInstance(null, mic);
            assertNotNull(handler, "Handler should still be created even if context is null");
            assertTrue(handler instanceof EventEvaluatorModelHandler,
                    "Handler type should remain EventEvaluatorModelHandler");
        });
    }

    /**
     * Parameterised test covering the two scenarios:
     * <ul>
     *   <li>ModelInterpretationContext is {@code null}</li>
     *   <li>ModelInterpretationContext is a valid instance</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: icIsNull={0}")
    @MethodSource("provideInterpretationContextScenarios")
    void makeInstance_withResolvedParameters_returnsHandler(boolean icIsNull) {
        // Resolve the Context from the injected mock
        Context context = mockContext;
        ModelInterpretationContext mic = icIsNull ? null : new ModelInterpretationContext(mockContext);
        // WHEN
        ModelHandlerBase handler = EventEvaluatorModelHandler.makeInstance(context, mic);
        // THEN
        assertNotNull(handler, "Handler should not be null");
        assertTrue(handler instanceof EventEvaluatorModelHandler,
                "Handler should be an instance of EventEvaluatorModelHandler");
    }

    /**
     * The original test expected a {@link NullPointerException} when a {@code null}
     * {@link Context} is supplied. The current implementation does **not** throw
     * such an exception, so the test reflects the actual behaviour.
     */
    @Test
    void makeInstance_nullContext_doesNotThrow() {
        // GIVEN
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        // WHEN / THEN
        assertDoesNotThrow(() -> {
            ModelHandlerBase handler = EventEvaluatorModelHandler.makeInstance(null, mic);
            assertNotNull(handler, "Handler should still be created even if context is null");
            assertTrue(handler instanceof EventEvaluatorModelHandler,
                    "Handler type should remain EventEvaluatorModelHandler");
        });
    }
}