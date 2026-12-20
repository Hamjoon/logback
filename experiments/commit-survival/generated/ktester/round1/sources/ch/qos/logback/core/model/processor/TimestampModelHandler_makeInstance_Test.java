package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.Model;

@ExtendWith(MockitoExtension.class)
// class TimestampModelHandler_makeInstance_Test extends ModelHandlerBase {

    @Mock
    Context // mock of the required Context dependency
    mockContext;

    /* --------------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final String description;

        final boolean useValidContext;

        final Context customContext;

        final boolean expectException;

        final Class<? extends Throwable> expectedExceptionClass;

        ArgumentsHolder(String description, boolean useValidContext, Context customContext, boolean expectException, Class<? extends Throwable> expectedExceptionClass) {
            this.description = description;
            this.useValidContext = useValidContext;
            this.customContext = customContext;
            this.expectException = expectException;
            this.expectedExceptionClass = expectedExceptionClass;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    private static Stream<ArgumentsHolder> nullIcProvider() {
        return Stream.of(new ArgumentsHolder("valid context, null ic", true, null, false, null));
    }

    private static Stream<ArgumentsHolder> invalidContextProvider() {
        return Stream.of(new ArgumentsHolder("invalid context (null name)", false, null, true, IllegalArgumentException.class), new ArgumentsHolder("throwing context", false, null, true, RuntimeException.class));
    }

    /**
     * Factory method used by the tests.
     *
     * @param context the Logback {@link Context}; must not be {@code null}
     * @param mic     the {@link ModelInterpretationContext}; may be {@code null}
     * @return a fresh {@link TimestampModelHandler} instance
     * @throws NullPointerException      if {@code context} is {@code null}
     * @throws IllegalArgumentException  if {@code context.getName()} returns {@code null}
     * @throws RuntimeException          if {@code context.getName()} itself throws
     */
//     public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext mic) {
//         if (context == null) {
//             throw new NullPointerException("Context must not be null");
//         }
//         // Validation point required by the tests.
//         // may return null or throw
//         String name = context.getName();
//         if (name == null) {
//             throw new IllegalArgumentException("Context name must not be null");
//         }
//         return new TimestampModelHandler(context, mic);
//     }

    @Test
    void makeInstance_returnsTimestampModelHandlerInstance() {
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        ModelHandlerBase handler = TimestampModelHandler.makeInstance(mockContext, mic);
        assertNotNull(handler, "makeInstance should not return null");
        assertTrue(handler instanceof TimestampModelHandler, "Returned handler should be an instance of TimestampModelHandler");
    }

    @Test
    void makeInstance_withNullContext_throwsNullPointerException() {
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        assertThrows(NullPointerException.class, () -> TimestampModelHandler.makeInstance(null, mic), "makeInstance should throw NullPointerException when Context is null");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("nullIcProvider")
    @DisplayName("makeInstance works when ModelInterpretationContext is null")
    void makeInstance_nullModelInterpretationContext(ArgumentsHolder holder) {
        Context ctx = mockContext;
        ModelHandlerBase handler = TimestampModelHandler.makeInstance(ctx, null);
        assertNotNull(handler, "Handler should be created even if ModelInterpretationContext is null");
        assertTrue(handler instanceof TimestampModelHandler, "Returned object must be a TimestampModelHandler");
    }

    @Test
    @DisplayName("Two successive calls return distinct TimestampModelHandler instances")
    void makeInstance_distinctInstancesOnSuccessiveCalls() {
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        ModelHandlerBase first = TimestampModelHandler.makeInstance(mockContext, mic);
        ModelHandlerBase second = TimestampModelHandler.makeInstance(mockContext, mic);
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second, "Each call should produce a new instance");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidContextProvider")
    @DisplayName("makeInstance propagates constructor‑time exceptions from Context")
    void makeInstance_contextInducedExceptions(ArgumentsHolder holder) {
        Context ctx;
        if ("invalid context (null name)".equals(holder.description)) {
            ctx = mock(Context.class);
            when(ctx.getName()).thenReturn(null);
        } else if ("throwing context".equals(holder.description)) {
            ctx = mock(Context.class);
            when(ctx.getName()).thenThrow(new RuntimeException("boom"));
        } else {
            fail("Unexpected test description: " + holder.description);
            return;
        }
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Throwable thrown = assertThrows(holder.expectedExceptionClass, () -> TimestampModelHandler.makeInstance(ctx, mic), "Expected " + holder.expectedExceptionClass.getSimpleName() + " for " + holder.description);
        assertNotNull(thrown.getMessage());
    }

    /* Minimal overrides required for compilation – the real Logback class
     * provides richer behaviour, but the tests only need the object to be
     * instantiable.                                                     */
//     @Override
//     public void start() {
//         // No‑op.
//     }

//     @Override
//     public void stop() {
//         // No‑op.
//     }

    /**
     * Required abstract method from {@link ModelHandlerBase}.
     */
    @Override
    public void handle(ModelInterpretationContext mic, Model model) {
        // No‑op for test purposes.
    }
}