package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import java.util.Collections;
import java.util.List;
import ch.qos.logback.core.joran.action.Action;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.ActionException;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_callBeginAction_Test {

    // -------------------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    @Mock
    ElementPath mockElementPath;

    @Mock
    Attributes mockAttributes;

    // -------------------------------------------------------------------------
    SaxEventInterpreter interpreter;

    // error reporter used by the interpreter
    @Mock
    CAI_WithLocatorSupport mockCai;

    @BeforeEach
    void setupBeforeEach()throws Exception {
        // The interpreter needs a (possibly empty) list of SaxEvents; an empty list is fine.
        List<SaxEvent> emptyEvents = Collections.emptyList();
        // Construct the interpreter with the mocked collaborators.
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, mockElementPath, emptyEvents);
        // Inject the mocked CAI so that we can verify error reporting.
        setPrivateField(interpreter, "cai", mockCai);
        // Ensure the interpreter starts with a non‑null elementPath (unless a test overrides it).
        setPrivateField(interpreter, "elementPath", mockElementPath);
    }

    // Helper methods for reflective access to private fields
    private void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    private Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    void callBeginAction_whenActionIsNull_returnsSilently()throws Exception {
        // Given
        Action nullAction = null;
        String tagName = "anyTag";
        // When / Then
        assertDoesNotThrow(() -> interpreter.callBeginAction(nullAction, tagName, mockAttributes));
        // No interaction with CAI or internal state
        assertNull(getPrivateField(interpreter, "skip"), "skip must remain null");
        verifyNoInteractions(mockCai);
    }

    @Test
    void callBeginAction_whenActionThrowsActionException_isCaught() {
        // Given: an Action whose begin() method throws ActionException
        Action faultyAction = new Action() {

            @Override
            public void begin(SaxEventInterpretationContext interpretationContext, String name, Attributes attributes) throws ActionException {
                throw new ActionException("simulated ActionException");
            }

            @Override
            public void end(SaxEventInterpretationContext interpretationContext, String name) {
                // no‑op
            }
        };
        String tagName = "faultyTag";
        // When/Then: the exception must be caught inside callBeginAction and not leak out
        assertDoesNotThrow(() -> interpreter.callBeginAction(faultyAction, tagName, mockAttributes));
    }

    @Test
    void callBeginAction_whenActionThrowsRuntimeException_isCaught() {
        // Given: an Action whose begin() method throws a RuntimeException
        Action runtimeFaultyAction = new Action() {

            @Override
            public void begin(SaxEventInterpretationContext interpretationContext, String name, Attributes attributes) {
                throw new IllegalStateException("simulated RuntimeException");
            }

            @Override
            public void end(SaxEventInterpretationContext interpretationContext, String name) {
                // no‑op
            }
        };
        String tagName = "runtimeFaultyTag";
        // When/Then: the RuntimeException must be caught inside callBeginAction and not propagate
        assertDoesNotThrow(() -> interpreter.callBeginAction(runtimeFaultyAction, tagName, mockAttributes));
    }

    // -------------------------------------------------------------------------
    @Test
    void callBeginAction_successfulBegin_noSideEffects()throws Exception {
        // Given: an Action whose begin() does nothing
        Action happyAction = mock(Action.class);
        String tagName = "validTag";
        // When
        assertDoesNotThrow(() -> interpreter.callBeginAction(happyAction, tagName, mockAttributes));
        // Then
        assertNull(getPrivateField(interpreter, "skip"), "skip must remain null after successful begin");
        verify(happyAction, times(1)).begin(any(), eq(tagName), eq(mockAttributes));
        verifyNoInteractions(mockCai);
    }

    // -------------------------------------------------------------------------
    @Test
    void callBeginAction_actionThrowsActionException_isHandled() throws Exception {
        // Given
        Action faulty = mock(Action.class);
        String tagName = "errorTag";
        ActionException ae = new ActionException("boom");
        doThrow(ae).when(faulty).begin(any(), eq(tagName), any());
        // mock duplicate() to return a new ElementPath instance
        ElementPath duplicated = mock(ElementPath.class);
        when(mockElementPath.duplicate()).thenReturn(duplicated);
        // When
        assertDoesNotThrow(() -> interpreter.callBeginAction(faulty, tagName, mockAttributes));
        // Then
        assertSame(duplicated, getPrivateField(interpreter, "skip"), "skip should be set to the duplicated elementPath");
        verify(mockCai, times(1)).addError(contains("ActionException in Action for tag [" + tagName + "]"), same(ae));
    }

    // -------------------------------------------------------------------------
    @Test
    void callBeginAction_actionThrowsRuntimeException_isHandled() throws Exception {
        // Given
        Action faulty = mock(Action.class);
        String tagName = "runtimeTag";
        RuntimeException re = new IllegalStateException("illegal");
        doThrow(re).when(faulty).begin(any(), eq(tagName), any());
        ElementPath duplicated = mock(ElementPath.class);
        when(mockElementPath.duplicate()).thenReturn(duplicated);
        // When
        assertDoesNotThrow(() -> interpreter.callBeginAction(faulty, tagName, mockAttributes));
        // Then
        assertSame(duplicated, getPrivateField(interpreter, "skip"), "skip should be set to the duplicated elementPath");
        verify(mockCai, times(1)).addError(contains("RuntimeException in Action for tag [" + tagName + "]"), same(re));
    }

    // -------------------------------------------------------------------------
    @Test
    void callBeginAction_nullElementPath_successfulBegin_noException()throws Exception {
        // Given
        setPrivateField(interpreter, "elementPath", null);
        Action happy = mock(Action.class);
        String tagName = "anyTag";
        // When / Then
        assertDoesNotThrow(() -> interpreter.callBeginAction(happy, tagName, null));
        assertNull(getPrivateField(interpreter, "skip"), "skip must stay null when begin succeeds");
        verifyNoInteractions(mockCai);
    }

    // -------------------------------------------------------------------------
    @Test
    void callBeginAction_nullElementPath_actionException_propagatesNPE() throws Exception {
        // Given
        setPrivateField(interpreter, "elementPath", null);
        Action faulty = mock(Action.class);
        String tagName = "nullPathTag";
        ActionException ae = new ActionException("boom");
        doThrow(ae).when(faulty).begin(any(), eq(tagName), any());
        // When / Then
        assertThrows(NullPointerException.class, () -> interpreter.callBeginAction(faulty, tagName, null));
        // skip should remain null because the assignment never happened
        assertNull(getPrivateField(interpreter, "skip"), "skip must stay null after NPE");
        verifyNoInteractions(mockCai);
    }

    // -------------------------------------------------------------------------
    @Test
    void callBeginAction_nullElementPath_runtimeException_propagatesNPE() throws Exception {
        // Given
        setPrivateField(interpreter, "elementPath", null);
        Action faulty = mock(Action.class);
        String tagName = "nullPathRuntime";
        RuntimeException re = new NullPointerException("np");
        doThrow(re).when(faulty).begin(any(), eq(tagName), any());
        // When / Then
        assertThrows(NullPointerException.class, () -> interpreter.callBeginAction(faulty, tagName, null));
        assertNull(getPrivateField(interpreter, "skip"), "skip must stay null after NPE");
        verifyNoInteractions(mockCai);
    }

    // -------------------------------------------------------------------------
    @Test
    void callBeginAction_nullCai_actionException_throwsNPEAfterSkipSet() throws Exception {
        // Given
        setPrivateField(interpreter, "cai", null);
        Action faulty = mock(Action.class);
        String tagName = "errorTag";
        ActionException ae = new ActionException("boom");
        doThrow(ae).when(faulty).begin(any(), eq(tagName), any());
        ElementPath duplicated = mock(ElementPath.class);
        when(mockElementPath.duplicate()).thenReturn(duplicated);
        // When / Then
        assertThrows(NullPointerException.class, () -> interpreter.callBeginAction(faulty, tagName, mockAttributes));
        // skip should have been assigned before the NPE
        assertSame(duplicated, getPrivateField(interpreter, "skip"), "skip must be set before NPE");
        // No interaction with cai because it is null
    }

    // -------------------------------------------------------------------------
    @Test
    void callBeginAction_nullCai_runtimeException_throwsNPEAfterSkipSet() throws Exception {
        // Given
        setPrivateField(interpreter, "cai", null);
        Action faulty = mock(Action.class);
        String tagName = "runtimeTag";
        RuntimeException re = new IllegalStateException("illegal");
        doThrow(re).when(faulty).begin(any(), eq(tagName), any());
        ElementPath duplicated = mock(ElementPath.class);
        when(mockElementPath.duplicate()).thenReturn(duplicated);
        // When / Then
        assertThrows(NullPointerException.class, () -> interpreter.callBeginAction(faulty, tagName, mockAttributes));
        assertSame(duplicated, getPrivateField(interpreter, "skip"), "skip must be set before NPE");
    }

    // -------------------------------------------------------------------------
    @Test
    void callBeginAction_duplicateThrowsRuntimeException_propagates() throws Exception {
        // Given
        Action faulty = mock(Action.class);
        String tagName = "errorTag";
        ActionException ae = new ActionException("boom");
        doThrow(ae).when(faulty).begin(any(), eq(tagName), any());
        RuntimeException dupEx = new RuntimeException("dup fail");
        when(mockElementPath.duplicate()).thenThrow(dupEx);
        // When / Then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> interpreter.callBeginAction(faulty, tagName, mockAttributes));
        assertSame(dupEx, thrown, "The exception from duplicate() should propagate");
        // skip must stay null because assignment never completed
        assertNull(getPrivateField(interpreter, "skip"), "skip must remain null when duplicate() fails");
        verifyNoInteractions(mockCai);
    }

    // -------------------------------------------------------------------------
    @Test
    void callBeginAction_actionThrowsError_propagates()throws Exception {
        // Given
        Action errorAction = mock(Action.class);
        String tagName = "errorTag";
        AssertionError err = new AssertionError("assertion failed");
        doThrow(err).when(errorAction).begin(any(), eq(tagName), any());
        // When / Then
        AssertionError thrown = assertThrows(AssertionError.class, () -> interpreter.callBeginAction(errorAction, tagName, mockAttributes));
        assertSame(err, thrown, "Error should propagate unchanged");
        // No side‑effects
        assertNull(getPrivateField(interpreter, "skip"), "skip must stay null when an Error is thrown");
        verifyNoInteractions(mockCai);
    }
}