package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import java.util.Collections;
import java.util.List;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.joran.spi.ActionException;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_callBeginAction_Test {

    private SaxEventInterpreter interpreter;

    @Mock
    private Context mockContext;

    @Mock
    private RuleStore mockRuleStore;

    @Mock
    private CAI_WithLocatorSupport mockCai;

    @BeforeEach
    void setupBeforeEach() {
        // Minimal, non‑null arguments required by the constructor
        ElementPath initialPath = new ElementPath();
        List<SaxEvent> emptyEvents = Collections.emptyList();
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, initialPath, emptyEvents);
        // Replace the internally created CAI_WithLocatorSupport with a Mockito mock
        try {
            java.lang.reflect.Field caiField = SaxEventInterpreter.class.getDeclaredField("cai");
            caiField.setAccessible(true);
            caiField.set(interpreter, mockCai);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to inject mock CAI", e);
        }
    }

    @Test
    void callBeginAction_nullAction_returnsImmediately()throws Exception {
        // Given
        Attributes attrs = mock(Attributes.class);
        // When / Then – simply ensure no exception is thrown and no interaction occurs
        assertDoesNotThrow(() -> interpreter.callBeginAction(null, "anyTag", attrs));
        verifyNoInteractions(mockCai);
        // also verify that the private 'skip' field stays null
        Field skipField = SaxEventInterpreter.class.getDeclaredField("skip");
        skipField.setAccessible(true);
        assertNull(skipField.get(interpreter), "skip must remain null when action is null");
    }

    @Test
    void callBeginAction_validAction_invokesBegin()throws Exception {
        // Given
        Action mockAction = mock(Action.class);
        Attributes attrs = mock(Attributes.class);
        String tagName = "testTag";
        // When
        interpreter.callBeginAction(mockAction, tagName, attrs);
        // Then
        verify(mockAction).begin(any(SaxEventInterpretationContext.class), eq(tagName), eq(attrs));
        // no error should be logged
        verifyNoInteractions(mockCai);
        // skip must stay null
        Field skipField = SaxEventInterpreter.class.getDeclaredField("skip");
        skipField.setAccessible(true);
        assertNull(skipField.get(interpreter), "skip must stay null on successful begin");
    }

    @Test
    void callBeginAction_actionThrowsActionException_isCaughtAndLogged()throws Exception {
        // Given
        Action mockAction = mock(Action.class);
        Attributes attrs = mock(Attributes.class);
        String tagName = "actionExceptionTag";
        ActionException thrown = new ActionException("boom");
        doThrow(thrown).when(mockAction).begin(any(), anyString(), any());
        // When
        assertDoesNotThrow(() -> interpreter.callBeginAction(mockAction, tagName, attrs));
        // Then – error must be reported via CAI_WithLocatorSupport
        verify(mockCai).addError(contains("ActionException in Action for tag [" + tagName + "]"), eq(thrown));
        // Verify that 'skip' was set to a duplicate of the current elementPath
        Field skipField = SaxEventInterpreter.class.getDeclaredField("skip");
        skipField.setAccessible(true);
        Object skipObj = skipField.get(interpreter);
        assertNotNull(skipObj, "skip should be set when ActionException occurs");
        assertTrue(skipObj instanceof ElementPath, "skip must be an ElementPath");
        // The duplicate should be a *different* instance but equal in content.
        Field elementPathField = SaxEventInterpreter.class.getDeclaredField("elementPath");
        elementPathField.setAccessible(true);
        ElementPath original = (ElementPath) elementPathField.get(interpreter);
        ElementPath duplicate = (ElementPath) skipObj;
        assertNotSame(original, duplicate, "skip must be a different instance from elementPath");
        // Assuming ElementPath implements proper equals; if not, at least ensure non‑null.
    }

    @Test
    void callBeginAction_actionThrowsRuntimeException_isCaughtAndLogged()throws Exception {
        // Given
        Action mockAction = mock(Action.class);
        Attributes attrs = mock(Attributes.class);
        String tagName = "runtimeExceptionTag";
        RuntimeException thrown = new IllegalStateException("runtime");
        doThrow(thrown).when(mockAction).begin(any(), anyString(), any());
        // When
        assertDoesNotThrow(() -> interpreter.callBeginAction(mockAction, tagName, attrs));
        // Then – error must be reported via CAI_WithLocatorSupport
        verify(mockCai).addError(contains("RuntimeException in Action for tag [" + tagName + "]"), eq(thrown));
        // Verify skip handling as in the ActionException case
        Field skipField = SaxEventInterpreter.class.getDeclaredField("skip");
        skipField.setAccessible(true);
        Object skipObj = skipField.get(interpreter);
        assertNotNull(skipObj, "skip should be set when RuntimeException occurs");
    }

    @Test
    void callBeginAction_nullTagAndAttrs_runtimeExceptionHandled() throws Exception {
        // Given
        Action mockAction = mock(Action.class);
        String tagName = null;
        Attributes attrs = null;
        NullPointerException npe = new NullPointerException("null tag");
        // The mock will throw NPE regardless of the arguments it receives
        doThrow(npe).when(mockAction).begin(any(), isNull(), isNull());
        // When
        assertDoesNotThrow(() -> interpreter.callBeginAction(mockAction, tagName, attrs));
        // Then – verify that begin was called with null arguments
        verify(mockAction).begin(any(SaxEventInterpretationContext.class), isNull(), isNull());
        // Verify that the error was logged as a RuntimeException (NPE is a RuntimeException)
        verify(mockCai).addError(contains("RuntimeException in Action for tag [null]"), eq(npe));
        // Verify skip is set
        Field skipField = SaxEventInterpreter.class.getDeclaredField("skip");
        skipField.setAccessible(true);
        Object skipObj = skipField.get(interpreter);
        assertNotNull(skipObj, "skip must be set when a RuntimeException occurs with null tag/attrs");
    }

    @Test
    void callBeginAction_nullElementPath_actionException_throwsNullPointerException() throws Exception {
        // Given
        // Force elementPath to be null via reflection
        Field elementPathField = SaxEventInterpreter.class.getDeclaredField("elementPath");
        elementPathField.setAccessible(true);
        elementPathField.set(interpreter, null);
        Action mockAction = mock(Action.class);
        String tagName = "someTag";
        Attributes attrs = mock(Attributes.class);
        ActionException actionEx = new ActionException("boom");
        doThrow(actionEx).when(mockAction).begin(any(), anyString(), any());
        // When / Then – the interpreter will attempt elementPath.duplicate() and
        // throw a NullPointerException before it can call cai.addError.
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> interpreter.callBeginAction(mockAction, tagName, attrs), "Expected NullPointerException because elementPath is null");
        // The original ActionException should be the cause of the NPE? In this
        // implementation the NPE occurs first, so we just ensure the NPE is thrown.
        assertNull(thrown.getCause(), "The NPE should not have a cause in this scenario");
        // Verify that cai.addError was never invoked
        verifyNoInteractions(mockCai);
    }
}