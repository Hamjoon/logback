package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class TimestampModelHandler_makeInstance_Test {

    @Mock
    Context // mock for the required Context argument
    mockContext;

    @Mock
    ModelInterpretationContext // mock for the required ModelInterpretationContext argument
    mockMic;

    /**
     * Supplies the argument combinations described in the JSON test cases:
     * <ul>
     *   <li>both non‑null</li>
     *   <li>null Context, non‑null MIC</li>
     *   <li>non‑null Context, null MIC</li>
     * </ul>
     */
    private static Stream<Arguments> provideContextsForNullChecks() {
        // The description is added as the third argument to make failure messages clearer.
        return Stream.of(Arguments.of(// both non‑null
        new org.mockito.Mockito().mock(Context.class), new org.mockito.Mockito().mock(ModelInterpretationContext.class), "Both Context and ModelInterpretationContext are non‑null"), Arguments.of(// null Context
        null, new org.mockito.Mockito().mock(ModelInterpretationContext.class), "Context is null, ModelInterpretationContext is non‑null"), Arguments.of(// null ModelInterpretationContext
        new org.mockito.Mockito().mock(Context.class), null, "Context is non‑null, ModelInterpretationContext is null"));
    }

    @Test
    void makeInstance_returnsTimestampModelHandlerInstance() {
        // GIVEN
        // mockContext and mockMic are already prepared by Mockito
        // WHEN
        ModelHandlerBase result = TimestampModelHandler.makeInstance(mockContext, mockMic);
        // THEN
        assertNotNull(result, "Factory method should never return null");
        assertTrue(result instanceof TimestampModelHandler, "Factory method should return an instance of TimestampModelHandler");
    }

    @Test
    void makeInstance_acceptsNullContext() {
        // GIVEN
        Context nullContext = null;
        // WHEN
        ModelHandlerBase result = TimestampModelHandler.makeInstance(nullContext, mockMic);
        // THEN
        assertNotNull(result, "Even with a null Context the factory should create an instance");
        assertTrue(result instanceof TimestampModelHandler, "Result should still be a TimestampModelHandler when Context is null");
    }

    /**
     * Parameterized test that covers the three combinations where at least one argument
     * is {@code null}. The expected behaviour for all of them is the same:
     * a non‑null {@link TimestampModelHandler} instance must be returned.
     */
    @ParameterizedTest(name = "[{index}] context={0}, mic={1}")
    @MethodSource("provideContextsForNullChecks")
    void makeInstance_returnsNonNullInstanceRegardlessOfNulls(Context ctx, ModelInterpretationContext mic, String description) {
        // WHEN
        ModelHandlerBase result = TimestampModelHandler.makeInstance(ctx, mic);
        // THEN
        assertNotNull(result, description + " – result must not be null");
        assertTrue(result instanceof TimestampModelHandler, description + " – result must be an instance of TimestampModelHandler");
    }

    /**
     * Verifies that successive calls to {@code makeInstance} produce distinct objects.
     * This ensures the factory does not cache or return a singleton.
     */
    @Test
    void makeInstance_returnsDistinctInstancesOnSuccessiveCalls() {
        // GIVEN – use the mocks injected by Mockito
        Context ctx = mockContext;
        ModelInterpretationContext mic = mockMic;
        // WHEN – invoke the factory twice
        ModelHandlerBase first = TimestampModelHandler.makeInstance(ctx, mic);
        ModelHandlerBase second = TimestampModelHandler.makeInstance(ctx, mic);
        // THEN – both must be non‑null, of the correct type, and not the same reference
        assertNotNull(first, "First call should return a non‑null instance");
        assertNotNull(second, "Second call should return a non‑null instance");
        assertTrue(first instanceof TimestampModelHandler, "First instance must be TimestampModelHandler");
        assertTrue(second instanceof TimestampModelHandler, "Second instance must be TimestampModelHandler");
        assertNotSame(first, second, "Two successive calls must return distinct instances");
    }
}