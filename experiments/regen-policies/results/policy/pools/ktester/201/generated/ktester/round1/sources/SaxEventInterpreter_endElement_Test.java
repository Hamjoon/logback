package ch.qos.logback.core.joran.spi;

import org.xml.sax.Locator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Stack;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;

/**
 * Tests for {@link SaxEventInterpreter#endElement(EndEvent)}.
 */
@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_endElement_Test {

    // -----------------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    @Mock
    ElementPath mockInitialElementPath;

    @Mock
    Locator mockLocator;

    @Mock
    Action mockAction; // the action that should receive the end() callback

    SaxEventInterpreter interpreter;

    List<SaxEvent> emptyEventList = Collections.emptyList();

    @BeforeEach
    void setupBeforeEach() {
        // Create the interpreter with minimal required collaborators.
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, mockInitialElementPath, emptyEventList);
        // The actionStack field has package visibility, therefore the test class
        // (which lives in the same package) can manipulate it directly.
        Stack<Action> stack = new Stack<>();
        stack.push(mockAction);
        // inject our mock stack
        interpreter.actionStack = stack;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(mockContext, mockRuleStore, mockInitialElementPath, mockLocator, mockAction);
    }

    // -----------------------------------------------------------------------
    private EndEvent newEndEvent(String ns, String local, String qName, Locator locator) {
        try {
            var ctor = EndEvent.class.getDeclaredConstructor(String.class, String.class, String.class, Locator.class);
            ctor.setAccessible(true);
            return ctor.newInstance(ns, local, qName, locator);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    static Stream<Arguments> locatorHandlingProvider() {
        Locator nonNull = mock(Locator.class);
        return Stream.of(
                Arguments.of(nonNull, "non‑null locator"),
                Arguments.of(null, "null locator"));
    }

    static Stream<Arguments> namespaceTagProvider() {
        return Stream.of(
                Arguments.of("http://example.com/ns", "appender", "ns:appender"),
                Arguments.of("", "", ""),
                Arguments.of(null, null, null));
    }

    /**
     * Verifies that {@code endElement(EndEvent)}:
     * <ul>
     *   <li>stores the locator from the {@link EndEvent}</li>
     *   <li>delegates to the private {@code endElement(String, String, String)} method,
     *       which in turn calls {@link Action#end(SaxEventInterpretationContext, String)}</li>
     *   <li>removes the processed action from the internal action stack</li>
     * </ul>
     */
    @Test
    void endElement_shouldSetLocatorAndInvokeActionEnd() throws Exception {
        // GIVEN – an EndEvent carrying a mock Locator
        String ns = "http://example.com/ns";
        String local = "test";
        String qName = "test";
        EndEvent endEvent = newEndEvent(ns, local, qName, mockLocator);
        // WHEN
        interpreter.endElement(endEvent);
        // THEN – the interpreter must have stored the locator
        assertSame(mockLocator, interpreter.getLocator(),
                "The locator from EndEvent should be stored in the interpreter");
        // AND – the mock action's end method must have been invoked exactly once
        verify(mockAction, times(1)).end(any(SaxEventInterpretationContext.class), eq(qName));
        // AND – the action stack must be empty after processing the end element
        assertTrue(interpreter.actionStack.isEmpty(),
                "The action stack should be empty after the end element is processed");
    }

    // -----------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: locator={0}")
    @MethodSource("locatorHandlingProvider")
    void endElement_locatorHandling(Locator locator, String description) {
        EndEvent ev = newEndEvent("", "", "configuration", locator);
        interpreter.endElement(ev);
        assertSame(locator, interpreter.getLocator(),
                "Locator should be stored exactly as supplied");
    }

    // -----------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: ns={0}, local={1}, qName={2}")
    @MethodSource("namespaceTagProvider")
    void endElement_namespaceTagHandling(String ns, String local, String qName) {
        EndEvent ev = newEndEvent(ns, local, qName, null);
        // No exception should be thrown regardless of the values
        assertDoesNotThrow(() -> interpreter.endElement(ev));
    }

    // -----------------------------------------------------------------------
    @Test
    void endElement_nullEndEvent_throwsNPE() {
        assertThrows(NullPointerException.class,
                () -> interpreter.endElement(null),
                "Passing a null EndEvent should result in NPE");
    }

    // -----------------------------------------------------------------------
    @Test
    void endElement_nonEmptyStack_invokesActionAndEmptiesStack() throws Exception {
        EndEvent ev = newEndEvent("", "", "testTag", null);
        interpreter.endElement(ev);
        verify(mockAction, times(1)).end(any(SaxEventInterpretationContext.class), eq("testTag"));
        assertTrue(interpreter.actionStack.isEmpty(),
                "Stack should be empty after processing");
    }

    @Test
    void endElement_emptyStack_noActionInvoked() {
        // ensure empty
        interpreter.actionStack.clear();
        EndEvent ev = newEndEvent("", "", "emptyStackTag", null);
        // Should not throw and no interaction with mockAction
        assertDoesNotThrow(() -> interpreter.endElement(ev));
        verifyNoInteractions(mockAction);
    }

    // -----------------------------------------------------------------------
    @Test
    void endElement_skipNonMatching_skipUnchanged() {
        // arrange: set a non‑null skip that does NOT match the current tag
        ElementPath skipPath = mock(ElementPath.class);
        interpreter.skip = skipPath;
        EndEvent ev = newEndEvent("", "", "nonMatchingTag", null);
        interpreter.endElement(ev);
        // skip should remain the same instance
        assertSame(skipPath, interpreter.skip,
                "Skip should stay unchanged when tag does not match");
        // action stack should stay untouched (still contains mockAction)
        assertEquals(1, interpreter.actionStack.size(),
                "Action stack should not be modified when skip does not match");
    }

    @Test
    void endElement_skipMatching_clearsSkipAndProcessesAction() throws Exception {
        // arrange: spy interpreter to control getCopyOfElementPath()
        SaxEventInterpreter spyInterpreter = spy(interpreter);
        ElementPath currentPath = mock(ElementPath.class);
        doReturn(currentPath).when(spyInterpreter).getCopyOfElementPath();
        // make skip reference equal to the current path => match
        spyInterpreter.skip = currentPath;
        EndEvent ev = newEndEvent("", "", "matchingTag", null);
        spyInterpreter.endElement(ev);
        // skip should be cleared
        assertNull(spyInterpreter.skip,
                "Skip should be cleared after matching end tag");
        // action should have been invoked and popped
        verify(mockAction, times(1)).end(any(SaxEventInterpretationContext.class), eq("matchingTag"));
        assertTrue(spyInterpreter.actionStack.isEmpty(),
                "Action stack should be empty after processing matching skip");
    }

    // -----------------------------------------------------------------------
    @Test
    void endElement_localNameNull_usesQName() throws Exception {
        EndEvent ev = newEndEvent("", null, "ns:qualifiedTag", null);
        interpreter.endElement(ev);
        verify(mockAction, times(1)).end(any(SaxEventInterpretationContext.class), eq("ns:qualifiedTag"));
    }

    // -----------------------------------------------------------------------
    @Test
    void endElement_locatorPropagation_getterReturnsSameInstance() {
        Locator loc = mock(Locator.class);
        EndEvent ev = newEndEvent("", "", "config", loc);
        interpreter.endElement(ev);
        assertSame(loc, interpreter.getLocator(),
                "Getter should return the same Locator instance that was set");
    }

    // -----------------------------------------------------------------------
    @Test
    void endElement_nullActionOnStack_throwsNPE() {
        // stack with a single null element
        Stack<Action> stack = new Stack<>();
        stack.push(null);
        interpreter.actionStack = stack;
        EndEvent ev = newEndEvent("", "", "nullActionTag", null);
        assertThrows(NullPointerException.class,
                () -> interpreter.endElement(ev),
                "Calling endElement when top of stack is null should throw NPE");
    }

    // -----------------------------------------------------------------------
    @Test
    void endElement_actionEndThrows_exceptionPropagates() throws Exception {
        doThrow(new IllegalStateException("action failure"))
                .when(mockAction).end(any(SaxEventInterpretationContext.class), anyString());
        EndEvent ev = newEndEvent("", "", "exceptionTag", null);
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> interpreter.endElement(ev));
        assertEquals("action failure", ex.getMessage(),
                "Exception from Action.end should propagate unchanged");
    }

    // -----------------------------------------------------------------------
    @Test
    void endElement_skipMatchesButStackEmpty_throwsIllegalStateException() {
        // arrange: spy interpreter to make getCopyOfElementPath() return a known path
        SaxEventInterpreter spyInterpreter = spy(interpreter);
        ElementPath currentPath = mock(ElementPath.class);
        doReturn(currentPath).when(spyInterpreter).getCopyOfElementPath();
        // matching skip
        spyInterpreter.skip = currentPath;
        // empty stack
        spyInterpreter.actionStack.clear();
        EndEvent ev = newEndEvent("", "", "skipTag", null);
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> spyInterpreter.endElement(ev));
        assertNotNull(ex.getMessage(),
                "An IllegalStateException should be thrown when skip matches but no Action is available");
    }
}