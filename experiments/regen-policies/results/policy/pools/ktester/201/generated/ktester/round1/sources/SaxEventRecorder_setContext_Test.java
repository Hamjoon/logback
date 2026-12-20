package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.List;
// <-- added
import static org.mockito.ArgumentMatchers.*;
import ch.qos.logback.core.status.StatusListener;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_setContext_Test {

    private Context initialContext;

    private SaxEventRecorder recorder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh recorder for each test with a known initial context
        initialContext = new ContextBase();
        recorder = new SaxEventRecorder(initialContext);
        // Verify the constructor correctly set the initial context
        assertSame(initialContext, recorder.getContext(), "Recorder should be initialized with the provided context");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the test tidy
        recorder = null;
        initialContext = null;
    }

    /**
     * Retrieves the private {@code contextAwareImpl} field from the recorder.
     */
    private ContextAwareImpl getInternalImpl() throws Exception {
        Field f = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        f.setAccessible(true);
        return (ContextAwareImpl) f.get(recorder);
    }

    /**
     * Replaces the private {@code contextAwareImpl} field with the supplied instance.
     *
     * @param newImpl the new implementation (may be {@code null})
     */
    private void setInternalImpl(ContextAwareImpl newImpl) throws Exception {
        Field f = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        f.setAccessible(true);
        f.set(recorder, newImpl);
    }

    @Test
    void setContext_ShouldReplaceExistingContext() {
        // Given – a different context instance
        Context newContext = new ContextBase();
        // When – we invoke the method under test
        recorder.setContext(newContext);
        // Then – the recorder should now expose the new context
        assertSame(newContext, recorder.getContext(), "setContext should replace the previous context with the new one");
    }

    @Test
    void setContext_WithNull_ShouldAllowNullContext() {
        // When – we pass null to setContext
        recorder.setContext(null);
        // Then – getContext should return null (ContextAwareImpl permits null)
        assertNull(recorder.getContext(), "After setting a null context, getContext should return null");
    }

//     @Test
//     void setContext_DelegatesToContextAwareImpl_ExactlyOnce() throws Exception {
//         // Arrange – replace the internal impl with a Mockito spy
//         ContextAwareImpl realImpl = getInternalImpl();
//         ContextAwareImpl spyImpl = spy(realImpl);
//         setInternalImpl(spyImpl);
//         Context mockContext = mock(Context.class, "mockContext1");
//         // Act
//         recorder.setContext(mockContext);
//         // Assert – the spy's setContext should have been called once with the same argument
//         verify(spyImpl, times(1)).setContext(mockContext);
//         assertSame(mockContext, recorder.getContext(), "Recorder should expose the context that was passed to the impl");
//     }

    @Test
    void setContext_MultipleCalls_SecondOverridesFirst() {
        Context first = new ContextBase();
        Context second = new ContextBase();
        recorder.setContext(first);
        assertSame(first, recorder.getContext(), "First context should be stored after first call");
        recorder.setContext(second);
        assertSame(second, recorder.getContext(), "Second context should overwrite the first one");
    }

//     @Test
//     void setContext_RepeatedSameInstance_CallsImplEachTime() throws Exception {
//         // Arrange – spy the impl to count invocations
//         ContextAwareImpl spyImpl = spy(getInternalImpl());
//         setInternalImpl(spyImpl);
//         Context same = new ContextBase();
//         // Act – call twice with the same instance
//         recorder.setContext(same);
//         recorder.setContext(same);
//         // Assert – impl should have been invoked twice
//         verify(spyImpl, times(2)).setContext(same);
//         assertSame(same, recorder.getContext(), "Recorder should still return the same context after repeated calls");
//     }

    @Test
    void setContext_NullAfterNonNull_ClearsStoredContext() {
        Context nonNull = new ContextBase();
        recorder.setContext(nonNull);
        assertSame(nonNull, recorder.getContext(), "Non‑null context should be stored initially");
        recorder.setContext(null);
        assertNull(recorder.getContext(), "Calling setContext(null) should clear the stored context");
    }

//     @Test
//     void setContext_AnonymousContextImplementation_IsStoredCorrectly() {
//         // Use a Mockito mock as a lightweight anonymous implementation
//         Context anonymous = mock(Context.class);
//         recorder.setContext(anonymous);
//         assertSame(anonymous, recorder.getContext(), "Recorder should store and return the anonymous Context implementation");
//     }

    @Test
    void setContext_InternalImplIsNull_ThrowsNullPointerException() throws Exception {
        // Force the internal field to null via reflection
        setInternalImpl(null);
        Context any = new ContextBase();
        // The method should throw NPE because it tries to invoke setContext on a null reference
        assertThrows(NullPointerException.class, () -> recorder.setContext(any), "When internal ContextAwareImpl is null, setContext should throw NPE");
    }

//     @Test
//     void setContext_ImplThrowsRuntimeException_PropagatesException() throws Exception {
//         // Mock the internal impl to throw IllegalStateException on setContext
//         ContextAwareImpl throwingImpl = mock(ContextAwareImpl.class);
//         doThrow(new IllegalStateException("impl failure")).when(throwingImpl).setContext(any(Context.class));
//         setInternalImpl(throwingImpl);
//         Context ctx = new ContextBase();
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> recorder.setContext(ctx), "setContext should propagate runtime exceptions from the impl");
//         assertEquals("impl failure", ex.getMessage());
//     }

//     @Test
//     void setContext_NullContextWhenImplRejectsNull_ThrowsIllegalArgumentException() throws Exception {
//         // Mock impl that throws IllegalArgumentException when null is supplied
//         ContextAwareImpl rejectingImpl = mock(ContextAwareImpl.class);
//         doThrow(new IllegalArgumentException("null not allowed")).when(rejectingImpl).setContext(isNull());
//         setInternalImpl(rejectingImpl);
//         // Expect IllegalArgumentException from the recorder
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> recorder.setContext(null), "If the underlying impl rejects null, the exception should be propagated");
//         assertEquals("null not allowed", ex.getMessage());
//     }
}