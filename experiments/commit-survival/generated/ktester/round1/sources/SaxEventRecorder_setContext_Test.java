package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_setContext_Test {

    private Context initialContext;

    private Context newContext;

    private SaxEventRecorder recorder;

    private static class SetContextParam {

        final String description;

        final Context context;

        SetContextParam(String description, Context context) {
            this.description = description;
            this.context = context;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Two distinct, real Context instances for the happy‑path tests.
        initialContext = new ContextBase();
        newContext = new ContextBase();
        // Initialise the recorder with the initial context.
        // SaxEventRecorder has a constructor that accepts a Context.
        recorder = new SaxEventRecorder(initialContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required but keeps the pattern tidy.
        recorder = null;
        initialContext = null;
        newContext = null;
    }

    /* -------------------------------------------------------------
     *  Parameterised test that mirrors the JSON test cases
     * ------------------------------------------------------------- */
    private static Stream<SetContextParam> setContextParameters() {
        return Stream.of(new SetContextParam("MockContextA", new ContextBase()), new SetContextParam("null", null), new SetContextParam("MockContextB", new ContextBase()), new SetContextParam("MockContextC", new ContextBase()));
    }

    @Test
    void setContext_updatesContextCorrectly() {
        // Verify the recorder starts with the initial context.
        assertSame(initialContext, recorder.getContext(), "Recorder should initially hold the context supplied to its constructor");
        // Invoke the method under test.
        recorder.setContext(newContext);
        // The recorder's context should now be the new one.
        assertSame(newContext, recorder.getContext(), "Recorder should return the context passed to setContext");
    }

    @Test
    void setContext_allowsNullContext() {
        // Guard against NPE in the test itself.
        assertNotNull(recorder.getContext(), "Recorder should have a non‑null context before the null test");
        // Pass null to the method under test.
        recorder.setContext(null);
        // According to ContextAwareImpl's contract, a null context is acceptable.
        // The recorder should now report a null context.
        assertNull(recorder.getContext(), "Recorder should return null after setContext(null) is called");
    }

    @Test
    void setContext_multipleCallsReplacePreviousContext() {
        // First replacement – already covered by setContext_updatesContextCorrectly,
        // but we repeat here for clarity.
        recorder.setContext(newContext);
        assertSame(newContext, recorder.getContext(), "First replacement should store newContext");
        // Second replacement with a third distinct context.
        Context thirdContext = new ContextBase();
        recorder.setContext(thirdContext);
        assertSame(thirdContext, recorder.getContext(), "Second replacement should store the third context");
    }

    @Test
    void setContext_sameInstanceMultipleTimes_hasNoSideEffect() {
        // Call setContext with the same instance repeatedly.
        recorder.setContext(initialContext);
        assertSame(initialContext, recorder.getContext(), "First call with the same instance should keep the reference");
        recorder.setContext(initialContext);
        assertSame(initialContext, recorder.getContext(), "Second call with the same instance should still keep the reference");
    }

    @ParameterizedTest(name = "[{index}] setContext with {0}")
    @MethodSource("setContextParameters")
    void setContext_parameterised(SetContextParam param) {
        // Use the supplied context (may be null) and verify getContext() returns it.
        recorder.setContext(param.context);
        assertSame(param.context, recorder.getContext(), "Recorder should return the context that was set (" + param.description + ")");
    }

    @Test
    void setContext_throwsNullPointerExceptionWhenInternalImplIsNull() throws Exception {
        // Force the private field `contextAwareImpl` to null via reflection.
        Field implField = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        implField.setAccessible(true);
        implField.set(recorder, null);
        // The call should now throw NPE because we try to invoke setContext on a null reference.
        assertThrows(NullPointerException.class, () -> recorder.setContext(new ContextBase()), "When internal ContextAwareImpl is null, setContext should throw NullPointerException");
    }

    @Test
    void setContext_propagatesIllegalArgumentExceptionFromInternalImpl() throws Exception {
        // Create a mock ContextAwareImpl that throws IllegalArgumentException on setContext.
        ContextAwareImpl mockImpl = Mockito.mock(ContextAwareImpl.class);
        Mockito.doThrow(new IllegalArgumentException("mocked exception")).when(mockImpl).setContext(Mockito.any());
        // Replace the real impl with the mis‑behaving mock via reflection.
        Field implField = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        implField.setAccessible(true);
        implField.set(recorder, mockImpl);
        // Any context will trigger the mocked exception.
        Context anyContext = Mockito.mock(Context.class);
        // Verify that the exception is propagated unchanged.
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> recorder.setContext(anyContext), "setContext should propagate IllegalArgumentException thrown by ContextAwareImpl");
        assertEquals("mocked exception", thrown.getMessage(), "Exception message should match the one thrown by the mock");
    }
}
