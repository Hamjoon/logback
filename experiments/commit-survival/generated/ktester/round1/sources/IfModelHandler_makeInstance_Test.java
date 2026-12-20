package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link IfModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
@ExtendWith(MockitoExtension.class)
class IfModelHandler_makeInstance_Test {

    @Mock
    Context mockContext; // injected by Mockito

    // created in each test
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // ModelInterpretationContext needs a real Context instance; we can reuse the mock.
        mic = new ModelInterpretationContext(mockContext);
    }

    private static Stream<Arguments> makeInstanceArguments() {
        return Stream.of(
                // Standard case – both arguments non‑null
                Arguments.of(new ContextBase(),
                        mock(ModelInterpretationContext.class),
                        false,
                        "Standard case: both Context and ModelInterpretationContext are non‑null."),
                // Edge case – null Context (should throw NPE)
                Arguments.of(null,
                        mock(ModelInterpretationContext.class),
                        true,
                        "Edge case: Context is null, expecting NullPointerException."),
                // Edge case – null ModelInterpretationContext (still ok)
                Arguments.of(new ContextBase(),
                        null,
                        false,
                        "Edge case: ModelInterpretationContext is null, still should create handler."),
                // Both arguments null – expecting NPE
                Arguments.of(null,
                        null,
                        true,
                        "Both arguments null – expecting NullPointerException.")
        );
    }

    @Test
    void makeInstance_returnsNonNullIfModelHandler() {
        // GIVEN – the mock Context and a ModelInterpretationContext are already prepared
        // (see @BeforeEach)
        // WHEN
        ModelHandlerBase handler = IfModelHandler.makeInstance(mockContext, mic);
        // THEN
        assertNotNull(handler, "makeInstance should not return null");
        assertTrue(handler instanceof IfModelHandler,
                "makeInstance should return an instance of IfModelHandler");
    }

    @Test
    void makeInstance_ignoresModelInterpretationContextArgument() {
        // GIVEN
        // Create a second ModelInterpretationContext with a different mock Context
        Context anotherMockContext = mock(Context.class);
        ModelInterpretationContext anotherMic = new ModelInterpretationContext(anotherMockContext);
        // WHEN
        ModelHandlerBase handler = IfModelHandler.makeInstance(mockContext, anotherMic);
        // THEN
        assertNotNull(handler, "Result should not be null even when a different MIC is supplied");
        assertTrue(handler instanceof IfModelHandler,
                "Result should still be an IfModelHandler regardless of the MIC argument");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("makeInstanceArguments")
    void makeInstance_variousInputs(Context ctx,
                                    ModelInterpretationContext ic,
                                    boolean expectException,
                                    String description) {
        // GIVEN – arguments prepared by the method source
        // WHEN / THEN
        if (expectException) {
            // The factory method should propagate the NPE thrown by the constructor.
            assertThrows(NullPointerException.class,
                    () -> IfModelHandler.makeInstance(ctx, ic),
                    "Expected NullPointerException for null Context");
        } else {
            ModelHandlerBase handler = IfModelHandler.makeInstance(ctx, ic);
            assertNotNull(handler, "Handler must not be null");
            assertTrue(handler instanceof IfModelHandler,
                    "Handler should be an instance of IfModelHandler");

            // Verify that the internal Context reference equals the supplied Context.
            // The field is defined in the superclass ModelHandlerBase as 'context'.
            try {
                Field contextField = ModelHandlerBase.class.getDeclaredField("context");
                contextField.setAccessible(true);
                Object internalCtx = contextField.get(handler);
                assertSame(ctx, internalCtx,
                        "The handler's internal Context should be the same instance supplied to makeInstance");
            } catch (NoSuchFieldException | IllegalAccessException e) {
                fail("Reflection failed while accessing the internal Context field: " + e);
            }
        }
    }

    @Test
    void makeInstance_distinctInstances() {
        // GIVEN
        Context realContext = new ContextBase();
        ModelInterpretationContext mic1 = new ModelInterpretationContext(realContext);
        ModelInterpretationContext mic2 = new ModelInterpretationContext(realContext);
        // WHEN
        ModelHandlerBase handler1 = IfModelHandler.makeInstance(realContext, mic1);
        ModelHandlerBase handler2 = IfModelHandler.makeInstance(realContext, mic2);
        // THEN
        assertNotNull(handler1, "First handler must not be null");
        assertNotNull(handler2, "Second handler must not be null");
        assertTrue(handler1 instanceof IfModelHandler && handler2 instanceof IfModelHandler,
                "Both handlers should be instances of IfModelHandler");
        assertNotSame(handler1, handler2,
                "Two successive calls to makeInstance should return distinct handler instances");
    }
}