package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_setContext_Test {

    private Context initialContext;

    private Context newContext;

    private SaxEventRecorder recorder;

    // -------------------------------------------------------------------------
    @Mock
    Context mockContext1;

    @Mock
    Context mockContext2;

    @Mock
    Context anyContext;

    // -------------------------------------------------------------------------
    private static class ArgumentsHolder {

        final String caseId;

        final String contextFieldName;

        final String description;

        ArgumentsHolder(String caseId, String contextFieldName, String description) {
            this.caseId = caseId;
            this.contextFieldName = contextFieldName;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create two independent Context instances.
        initialContext = new ContextBase();
        newContext = new ContextBase();
        // Initialise the recorder with the initial context.
        recorder = new SaxEventRecorder(initialContext);
        // Using a simple {@link ContextBase} instance is sufficient for the tests.
        recorder = new SaxEventRecorder(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop references – helps the garbage collector in long test suites.
        recorder = null;
        initialContext = null;
        newContext = null;
        // help GC in long-running suites
        recorder = null;
    }

    // -------------------------------------------------------------------------
    private static Stream<ArgumentsHolder> setContextProvider() {
        return Stream.of(new ArgumentsHolder("mockContext1", "mockContext1", "Verify that a non‑null Context passed to setContext is stored and returned by getContext."), new ArgumentsHolder("null", null, "Ensure that passing null does not throw and the internal context becomes null."), new ArgumentsHolder("mockContext2", "mockContext2", "Confirm that a second call to setContext overwrites the previous context."));
    }

    @Test
    void setContext_updatesContext_returnedByGetContext() {
        // Pre‑condition: the recorder should report the initial context.
        assertSame(initialContext, recorder.getContext(), "Recorder should initially hold the context supplied to the constructor");
        // Act: replace the context.
        recorder.setContext(newContext);
        // Post‑condition: the recorder must now return the new context.
        assertSame(newContext, recorder.getContext(), "Recorder should return the context that was set via setContext()");
    }

    @Test
    void setContext_multipleInvocations_lastOneWins() {
        Context thirdContext = new ContextBase();
        // First change.
        recorder.setContext(newContext);
        assertSame(newContext, recorder.getContext(), "After first setContext call, getContext should return the new context");
        // Second change.
        recorder.setContext(thirdContext);
        assertSame(thirdContext, recorder.getContext(), "After second setContext call, getContext should return the most recent context");
    }

    @Test
    void setContext_withNullContext_allowsNullRetrieval() {
        // Some implementations allow a null context; this test documents the current behaviour.
        recorder.setContext(null);
        assertNull(recorder.getContext(), "If setContext is called with null, getContext should return null");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("setContextProvider")
    void setContext_behaviour(String caseId, String contextFieldName, String description) throws Exception {
        // Resolve the actual Context instance from the field name.
        Context ctxToSet = null;
        if ("mockContext1".equals(contextFieldName)) {
            ctxToSet = mockContext1;
        } else if ("mockContext2".equals(contextFieldName)) {
            ctxToSet = mockContext2;
        }
        // else keep null for the "null" case
        // Pre‑condition: the recorder should initially hold the context supplied at construction.
        Context initial = recorder.getContext();
        assertNotNull(initial, "Initial context should not be null after construction");
        // Act: set the new context (could be null).
        recorder.setContext(ctxToSet);
        // Assert: getContext must return exactly the instance we passed (or null).
        assertSame(ctxToSet, recorder.getContext(), "After setContext, getContext should return the same instance that was supplied");
    }

    // -------------------------------------------------------------------------
    @Test
    void setContext_whenContextAwareImplIsNull_throwsNullPointerException() throws Exception {
        // Use reflection to nullify the private final field `contextAwareImpl`.
        Field implField = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        implField.setAccessible(true);
        // corrupt internal state
        implField.set(recorder, null);
        // Now invoking setContext should delegate to a null reference and throw NPE.
        assertThrows(NullPointerException.class, () -> recorder.setContext(anyContext), "When contextAwareImpl is null, setContext should throw NullPointerException");
    }
}
