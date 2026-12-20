package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.xml.sax.Attributes;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.spi.ActionException;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_callBeginAction_Test {

    // --------------------------------------------------------------------- //
    @Mock
    Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    @Mock
    CAI_WithLocatorSupport mockCai;

    @Mock
    Action mockAction;

    @Mock
    Attributes mockAttributes;

    // --------------------------------------------------------------------- //
    SaxEventInterpreter interpreter;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // a minimal, valid ElementPath (empty path is fine for the tests)
        ElementPath elementPath = new ElementPath();
        // The interpreter creates its own CAI_WithLocatorSupport instance in the
        // constructor, but we replace it with a Mockito mock so that we can verify
        // interactions (addError calls).  The replacement is done via reflection.
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, elementPath, Collections.emptyList());
        // ----------------------------------------------------------------- //
        // Inject the mock CAI_WithLocatorSupport into the private field `cai`
        // ----------------------------------------------------------------- //
        Field caiField = SaxEventInterpreter.class.getDeclaredField("cai");
        caiField.setAccessible(true);
        caiField.set(interpreter, mockCai);
    }

    // --------------------------------------------------------------------- //
    private static <T> T getPrivateField(Object target, String name, Class<T> type) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return type.cast(f.get(target));
    }

    // --------------------------------------------------------------------- //
    @Test
    void callBeginAction_whenApplicableActionIsNull_doesNothing() {
        // given
        String tagName = "someTag";
        // when
        interpreter.callBeginAction(null, tagName, mockAttributes);
        // then
        verifyNoInteractions(mockCai);
        verifyNoInteractions(mockAction);
    }

    // --------------------------------------------------------------------- //
    @Test
    void callBeginAction_whenActionBeginsSuccessfully_noErrorAdded() throws Exception {
        // given
        doNothing().when(mockAction).begin(any(SaxEventInterpretationContext.class), eq("myTag"), eq(mockAttributes));
        // when
        interpreter.callBeginAction(mockAction, "myTag", mockAttributes);
        // then
        verify(mockAction).begin(any(SaxEventInterpretationContext.class), eq("myTag"), eq(mockAttributes));
        verifyNoInteractions(mockCai);
        // skip must stay null
        assertNull(getPrivateField(interpreter, "skip", ElementPath.class));
    }

    // --------------------------------------------------------------------- //
    @Test
    void callBeginAction_whenActionThrowsActionException_errorAdded() throws Exception {
        // given
        ActionException ae = new ActionException("action failed");
        doThrow(ae).when(mockAction).begin(any(SaxEventInterpretationContext.class), anyString(), any(Attributes.class));
        // when
        interpreter.callBeginAction(mockAction, "faultyTag", mockAttributes);
        // then
        verify(mockAction).begin(any(SaxEventInterpretationContext.class), eq("faultyTag"), eq(mockAttributes));
        verify(mockCai).addError(contains("ActionException in Action for tag [faultyTag]"), eq(ae));
        // skip should be a duplicate of the current elementPath (non‑null)
        ElementPath skip = getPrivateField(interpreter, "skip", ElementPath.class);
        assertNotNull(skip);
    }

    // --------------------------------------------------------------------- //
    @Test
    void callBeginAction_whenActionThrowsRuntimeException_errorAdded() throws Exception {
        // given
        RuntimeException re = new RuntimeException("runtime failure");
        doThrow(re).when(mockAction).begin(any(SaxEventInterpretationContext.class), anyString(), any(Attributes.class));
        // when
        interpreter.callBeginAction(mockAction, "runtimeTag", mockAttributes);
        // then
        verify(mockAction).begin(any(SaxEventInterpretationContext.class), eq("runtimeTag"), eq(mockAttributes));
        verify(mockCai).addError(contains("RuntimeException in Action for tag [runtimeTag]"), eq(re));
        ElementPath skip = getPrivateField(interpreter, "skip", ElementPath.class);
        assertNotNull(skip);
    }

    // --------------------------------------------------------------------- //
    @Test
    void callBeginAction_withNullTagName_forwardsNull() throws Exception {
        // given
        doNothing().when(mockAction).begin(any(SaxEventInterpretationContext.class), isNull(), eq(mockAttributes));
        // when
        interpreter.callBeginAction(mockAction, null, mockAttributes);
        // then
        verify(mockAction).begin(any(SaxEventInterpretationContext.class), isNull(), eq(mockAttributes));
        verifyNoInteractions(mockCai);
        assertNull(getPrivateField(interpreter, "skip", ElementPath.class));
    }

    // --------------------------------------------------------------------- //
    @Test
    void callBeginAction_withNullAttributes_forwardsNull() throws Exception {
        // given
        doNothing().when(mockAction).begin(any(SaxEventInterpretationContext.class), eq("someTag"), isNull());
        // when
        interpreter.callBeginAction(mockAction, "someTag", null);
        // then
        verify(mockAction).begin(any(SaxEventInterpretationContext.class), eq("someTag"), isNull());
        verifyNoInteractions(mockCai);
        assertNull(getPrivateField(interpreter, "skip", ElementPath.class));
    }

    // --------------------------------------------------------------------- //
    @Test
    void callBeginAction_whenActionThrowsError_propagatesError()throws Exception {
        // given
        AssertionError error = new AssertionError("boom");
        doThrow(error).when(mockAction).begin(any(SaxEventInterpretationContext.class), anyString(), any(Attributes.class));
        // when / then
        AssertionError thrown = assertThrows(AssertionError.class, () -> interpreter.callBeginAction(mockAction, "errorTag", mockAttributes));
        assertSame(error, thrown);
        verify(mockAction).begin(any(SaxEventInterpretationContext.class), eq("errorTag"), eq(mockAttributes));
        verifyNoInteractions(mockCai);
        assertNull(getPrivateField(interpreter, "skip", ElementPath.class));
    }

    // --------------------------------------------------------------------- //
    @Test
    void callBeginAction_whenElementPathIsNull_andActionThrowsActionException_throwsNPE() throws Exception {
        // make elementPath null
        Field epField = SaxEventInterpreter.class.getDeclaredField("elementPath");
        epField.setAccessible(true);
        epField.set(interpreter, null);
        // Action throws ActionException
        ActionException ae = new ActionException("fail");
        doThrow(ae).when(mockAction).begin(any(SaxEventInterpretationContext.class), anyString(), any(Attributes.class));
        // expect NPE (from elementPath.duplicate())
        NullPointerException npe = assertThrows(NullPointerException.class, () -> interpreter.callBeginAction(mockAction, "nullPathTag", mockAttributes));
        assertNotNull(npe);
        // CAI should never be called because NPE occurs first
        verifyNoInteractions(mockCai);
        // skip remains null because assignment never happened
        assertNull(getPrivateField(interpreter, "skip", ElementPath.class));
    }

    // --------------------------------------------------------------------- //
    @Test
    void callBeginAction_whenCaiIsNull_andActionThrowsActionException_NPEAfterSkipSet() throws Exception {
        // set cai to null
        Field caiField = SaxEventInterpreter.class.getDeclaredField("cai");
        caiField.setAccessible(true);
        caiField.set(interpreter, null);
        ActionException ae = new ActionException("fail");
        doThrow(ae).when(mockAction).begin(any(SaxEventInterpretationContext.class), anyString(), any(Attributes.class));
        // NPE expected when trying to call cai.addError
        NullPointerException npe = assertThrows(NullPointerException.class, () -> interpreter.callBeginAction(mockAction, "exceptionTag", mockAttributes));
        assertNotNull(npe);
        // skip must have been set before the NPE
        ElementPath skip = getPrivateField(interpreter, "skip", ElementPath.class);
        assertNotNull(skip);
    }

    // --------------------------------------------------------------------- //
    @Test
    void callBeginAction_whenCaiIsNull_andActionThrowsRuntimeException_NPEAfterSkipSet() throws Exception {
        // set cai to null
        Field caiField = SaxEventInterpreter.class.getDeclaredField("cai");
        caiField.setAccessible(true);
        caiField.set(interpreter, null);
        RuntimeException re = new RuntimeException("boom");
        doThrow(re).when(mockAction).begin(any(SaxEventInterpretationContext.class), anyString(), any(Attributes.class));
        NullPointerException npe = assertThrows(NullPointerException.class, () -> interpreter.callBeginAction(mockAction, "runtimeTag", mockAttributes));
        assertNotNull(npe);
        // skip must have been set before the NPE
        ElementPath skip = getPrivateField(interpreter, "skip", ElementPath.class);
        assertNotNull(skip);
    }

    // --------------------------------------------------------------------- //
    @Test
    void callBeginAction_whenElementPathIsNull_andActionThrowsRuntimeException_throwsNPE() throws Exception {
        // make elementPath null
        Field epField = SaxEventInterpreter.class.getDeclaredField("elementPath");
        epField.setAccessible(true);
        epField.set(interpreter, null);
        RuntimeException re = new RuntimeException("boom");
        doThrow(re).when(mockAction).begin(any(SaxEventInterpretationContext.class), anyString(), any(Attributes.class));
        NullPointerException npe = assertThrows(NullPointerException.class, () -> interpreter.callBeginAction(mockAction, "runtimeTagNullPath", mockAttributes));
        assertNotNull(npe);
        verifyNoInteractions(mockCai);
        assertNull(getPrivateField(interpreter, "skip", ElementPath.class));
    }
}