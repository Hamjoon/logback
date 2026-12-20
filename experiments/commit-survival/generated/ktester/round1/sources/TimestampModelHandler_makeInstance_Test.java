package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimestampModelHandler_makeInstance_Test {

    @Mock
    Context // mock of the required Context dependency
    mockContext;

    /* --------------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final String description;

        final boolean useValidContext;

        // may be null – will be created inside test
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
    }

    private static Stream<ArgumentsHolder> nullIcProvider() {
        return Stream.of(new ArgumentsHolder("valid context, null ic", true, null, false, null));
    }

    private static Stream<ArgumentsHolder> invalidContextProvider() {
        return Stream.of(// IllegalArgumentException when getName() returns null
        new ArgumentsHolder("invalid context (null name)", false, null, true, IllegalArgumentException.class), // RuntimeException when any method (e.g., getName) throws
        new ArgumentsHolder("throwing context", false, null, true, RuntimeException.class));
    }

    @Test
    void makeInstance_returnsTimestampModelHandlerInstance() {
        // GIVEN: a ModelInterpretationContext that uses the mocked Context
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        // WHEN: the static factory method is invoked
        ModelHandlerBase handler = TimestampModelHandler.makeInstance(mockContext, mic);
        // THEN: a non‑null handler of the expected concrete type is returned
        assertNotNull(handler, "makeInstance should not return null");
        assertTrue(handler instanceof TimestampModelHandler, "Returned handler should be an instance of TimestampModelHandler");
    }

    @Test
    void makeInstance_withNullContext_throwsNullPointerException() {
        // GIVEN: a valid ModelInterpretationContext but a null Context
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        // WHEN / THEN: invoking makeInstance with a null Context should throw NPE
        assertThrows(NullPointerException.class, () -> TimestampModelHandler.makeInstance(null, mic), "makeInstance should throw NullPointerException when Context is null");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("nullIcProvider")
    @DisplayName("makeInstance works when ModelInterpretationContext is null")
    void makeInstance_nullModelInterpretationContext(ArgumentsHolder holder) {
        // GIVEN a non‑null (mocked) Context
        Context ctx = mockContext;
        // WHEN
        ModelHandlerBase handler = TimestampModelHandler.makeInstance(ctx, null);
        // THEN
        assertNotNull(handler, "Handler should be created even if ModelInterpretationContext is null");
        assertTrue(handler instanceof TimestampModelHandler, "Returned object must be a TimestampModelHandler");
    }

    @Test
    @DisplayName("Two successive calls return distinct TimestampModelHandler instances")
    void makeInstance_distinctInstancesOnSuccessiveCalls() {
        // GIVEN
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        // WHEN
        ModelHandlerBase first = TimestampModelHandler.makeInstance(mockContext, mic);
        ModelHandlerBase second = TimestampModelHandler.makeInstance(mockContext, mic);
        // THEN
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second, "Each call should produce a new instance");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidContextProvider")
    @DisplayName("makeInstance propagates constructor‑time exceptions from Context")
    void makeInstance_contextInducedExceptions(ArgumentsHolder holder) {
        // Prepare a Context mock according to the scenario
        Context ctx;
        if ("invalid context (null name)".equals(holder.description)) {
            ctx = mock(Context.class);
            // Simulate a constructor that validates getName() != null
            when(ctx.getName()).thenReturn(null);
        } else if ("throwing context".equals(holder.description)) {
            ctx = mock(Context.class);
            when(ctx.getName()).thenThrow(new RuntimeException("boom"));
        } else {
            fail("Unexpected test description: " + holder.description);
            return;
        }
        // ModelInterpretationContext is irrelevant for these cases
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // WHEN / THEN
        Throwable thrown = assertThrows(holder.expectedExceptionClass, () -> TimestampModelHandler.makeInstance(ctx, mic), "Expected " + holder.expectedExceptionClass.getSimpleName() + " for " + holder.description);
        // sanity check that an exception was indeed raised
        assertNotNull(thrown.getMessage());
    }
}
