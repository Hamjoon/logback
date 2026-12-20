package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.StartEvent;
import org.mockito.Mockito;
import java.util.Stack;
import static org.mockito.ArgumentMatchers.*;
import ch.qos.logback.core.joran.event.SaxEvent;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_endElement_Test {

    // ----- Mocks ------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    @Mock
    Locator mockLocator;

    // ----- System under test ------------------------------------------------
    SaxEventInterpreter interpreter;

    // ----- Test fixtures ----------------------------------------------------
    static final List<SaxEvent> EMPTY_EVENT_LIST = new ArrayList<>();

    @BeforeEach
    void setupBeforeEach() {
        // ElementPath can be a real instance – it has no side‑effects for this test.
        ElementPath initialPath = new ElementPath();
        // Create the interpreter with the mocked dependencies.
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, initialPath, EMPTY_EVENT_LIST);
    }

    /**
     * Utility method that uses reflection to instantiate {@link EndEvent}.
     *
     * @param namespaceURI the namespace URI
     * @param localName   the local name
     * @param qName       the qualified name
     * @param locator     the SAX locator
     * @return a fully constructed EndEvent
     */
    private static EndEvent createEndEvent(String namespaceURI, String localName, String qName, Locator locator) throws Exception {
        Class<EndEvent> clazz = EndEvent.class;
        Constructor<EndEvent> ctor = clazz.getDeclaredConstructor(String.class, String.class, String.class, Locator.class);
        ctor.setAccessible(true);
        return ctor.newInstance(namespaceURI, localName, qName, locator);
    }

    /**
     * Verify that {@code endElement(EndEvent)} stores the locator contained in the
     * {@link EndEvent} and makes it available via {@link SaxEventInterpreter#getLocator()}.
     */
    @Test
    void endElement_shouldStoreLocatorFromEndEvent() throws Exception {
        // Arrange – create a real EndEvent instance via reflection because its
        // constructor is package‑private.
        EndEvent endEvent = createEndEvent("ns", "local", "qName", mockLocator);
        // Act
        interpreter.endElement(endEvent);
        // Assert
        assertSame(mockLocator, interpreter.getLocator(), "The locator set by endElement should be the same instance provided in the EndEvent");
    }

    // -----------------------------------------------------------------------
    @Test
    void endElement_nullEndEvent_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> interpreter.endElement(null), "Passing a null EndEvent must result in NPE");
    }

    // -----------------------------------------------------------------------
    @Test
    void endElement_allFieldsNull_doesNotThrow_andLeavesStackUntouched() throws Exception {
        EndEvent endEvent = createEndEvent(null, null, null, null);
        // Ensure the stack is empty before the call
        assertTrue(interpreter.actionStack.isEmpty(), "Pre‑condition: stack must be empty");
        // No exception expected
        assertDoesNotThrow(() -> interpreter.endElement(endEvent));
        // Stack must still be empty and skip must stay null
        assertTrue(interpreter.actionStack.isEmpty(), "Stack must remain empty");
        assertNull(interpreter.skip, "Skip flag must stay null");
    }

    // -----------------------------------------------------------------------
//     @Test
//     void endElement_normalProcessing_popsActionAndClearsLocator() throws Exception {
//         // Arrange: push a mock Action and stub getApplicableAction to return it
//         Action mockAction = mock(Action.class);
//         interpreter.actionStack = new Stack<>();
//         interpreter.actionStack.push(mockAction);
//         SaxEventInterpreter spy = Mockito.spy(interpreter);
//         // The private endElement method will call getApplicableAction; we stub it
//         doReturn(mockAction).when(spy).getApplicableAction(any(ElementPath.class), any());
//         EndEvent endEvent = createEndEvent("http://example.com/ns", "configuration", "ns:configuration", mockLocator);
//         // Act
//         spy.endElement(endEvent);
//         // Assert
//         // end() must be invoked
//         verify(mockAction).end();
//         assertTrue(spy.actionStack.isEmpty(), "Action stack must be empty after popping");
//         assertNull(spy.skip, "Skip must remain null");
//         assertSame(mockLocator, spy.getLocator(), "Locator must be stored");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void endElement_withoutNamespace_usesQNameWhenLocalNameEmpty() throws Exception {
//         Action mockAction = mock(Action.class);
//         interpreter.actionStack = new Stack<>();
//         interpreter.actionStack.push(mockAction);
//         SaxEventInterpreter spy = Mockito.spy(interpreter);
//         doReturn(mockAction).when(spy).getApplicableAction(any(ElementPath.class), any());
//         // localName is empty, qName is provided
//         EndEvent endEvent = createEndEvent("", "", "appender", mockLocator);
//         spy.endElement(endEvent);
//         verify(mockAction).end();
//         assertTrue(spy.actionStack.isEmpty(), "Stack must be empty after processing");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void endElement_skipMode_clearsSkipWithoutTouchingStack() throws Exception {
//         // Arrange: set skip flag and push an Action that should NOT be touched
//         // non‑null indicates skip mode
//         interpreter.skip = new ElementPath();
//         Action mockAction = mock(Action.class);
//         interpreter.actionStack = new Stack<>();
//         interpreter.actionStack.push(mockAction);
//         EndEvent endEvent = createEndEvent("http://example.com/ns", "skipMe", "ns:skipMe", mockLocator);
//         // Act
//         interpreter.endElement(endEvent);
//         // Assert
//         assertNull(interpreter.skip, "Skip flag must be cleared after the matching end element");
//         // Action stack must stay unchanged
//         assertEquals(1, interpreter.actionStack.size(), "Action stack must not be altered in skip mode");
//         verify(mockAction, never()).end();
//     }

    // -----------------------------------------------------------------------
    @Test
    void endElement_nestedSkip_keepsOuterSkipUnchanged() throws Exception {
        // Arrange: outer skip already set
        ElementPath outerSkip = new ElementPath();
        interpreter.skip = outerSkip;
        // No actions on stack
        interpreter.actionStack = new Stack<>();
        // EndEvent for an inner element while outer skip is active
        EndEvent innerEnd = createEndEvent("", "inner", "inner", mockLocator);
        // Act
        interpreter.endElement(innerEnd);
        // Assert: skip must still point to the outer element
        assertSame(outerSkip, interpreter.skip, "Outer skip must remain unchanged for nested end element");
        assertTrue(interpreter.actionStack.isEmpty(), "Stack should remain empty");
    }

    // -----------------------------------------------------------------------
//     @Test
//     void endElement_emptyActionStack_throwsEmptyStackException() throws Exception {
//         // No actions pushed, getApplicableAction returns a mock (so pop will be attempted)
//         Action mockAction = mock(Action.class);
//         SaxEventInterpreter spy = Mockito.spy(interpreter);
//         doReturn(mockAction).when(spy).getApplicableAction(any(ElementPath.class), any());
//         EndEvent endEvent = createEndEvent("", "orphan", "orphan", mockLocator);
//         assertThrows(java.util.EmptyStackException.class, () -> spy.endElement(endEvent), "Calling endElement with an empty actionStack must raise EmptyStackException");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void endElement_nullApplicableAction_throwsNullPointerException() throws Exception {
//         // Stack contains an Action, but getApplicableAction returns null
//         Action dummy = mock(Action.class);
//         interpreter.actionStack = new Stack<>();
//         interpreter.actionStack.push(dummy);
//         SaxEventInterpreter spy = Mockito.spy(interpreter);
//         doReturn(null).when(spy).getApplicableAction(any(ElementPath.class), any());
//         EndEvent endEvent = createEndEvent("", "unknownElement", "ns:unknownElement", mockLocator);
//         assertThrows(NullPointerException.class, () -> spy.endElement(endEvent), "When getApplicableAction returns null, a NPE is expected");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void endElement_NOPAction_isPoppedLikeAnyOtherAction() throws Exception {
//         // Push a real NOPAction onto the stack
//         NOPAction nop = new NOPAction();
//         interpreter.actionStack = new Stack<>();
//         interpreter.actionStack.push(nop);
//         SaxEventInterpreter spy = Mockito.spy(interpreter);
//         // getApplicableAction should return the same NOPAction instance
//         doReturn(nop).when(spy).getApplicableAction(any(ElementPath.class), any());
//         EndEvent endEvent = createEndEvent("", "nop", "nop", mockLocator);
//         // Act
//         spy.endElement(endEvent);
//         // Assert
//         assertTrue(spy.actionStack.isEmpty(), "NOPAction must be removed from the stack");
//         // No exception means the NOPAction's end() (which does nothing) was called safely
//     }

    // -----------------------------------------------------------------------
    @Test
    void endElement_malformedQName_throwsIllegalArgumentException() throws Exception {
        // Use a qName that contains illegal XML characters
        EndEvent badQNameEvent = createEndEvent("http://example.com/ns", "", "invalid<>tag", mockLocator);
        // The interpreter is expected to validate the tag name and throw IAE
        assertThrows(IllegalArgumentException.class, () -> interpreter.endElement(badQNameEvent), "Malformed qName must cause IllegalArgumentException");
    }

    // -----------------------------------------------------------------------
//     @Test
//     void endElement_nonActionObjectInStack_throwsClassCastException() throws Exception {
//         // Seed the stack with a non‑Action object (e.g., a plain String)
//         interpreter.actionStack = new Stack<>();
//         // Use a raw cast to bypass generic compile‑time checking
//         ((Stack) interpreter.actionStack).push("I am not an Action");
//         // Stub getApplicableAction to return a mock Action (won't be reached)
//         SaxEventInterpreter spy = Mockito.spy(interpreter);
//         doReturn(mock(Action.class)).when(spy).getApplicableAction(any(ElementPath.class), any());
//         EndEvent endEvent = createEndEvent("", "mismatch", "mismatch", mockLocator);
//         assertThrows(ClassCastException.class, () -> spy.endElement(endEvent), "Popping a non‑Action object must result in ClassCastException");
//     }
}