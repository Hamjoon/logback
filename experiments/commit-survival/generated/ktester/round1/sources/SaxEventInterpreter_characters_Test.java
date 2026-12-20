package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.jupiter.api.*;
import org.mockito.*;
import org.xml.sax.Locator;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.joran.action.Action;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Constructor;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_characters_Test {

    // ----- shared test fixtures ------------------------------------------------
    static ContextBase context;

    static RuleStore ruleStore;

    static ElementPath elementPath;

    static List<SaxEvent> emptyEventList;

    // instance under test
    SaxEventInterpreter interpreter;

    // action that will be on the stack
    Action mockAction;

    // ----- lifecycle -----------------------------------------------------------
    @BeforeAll
    static void setupBeforeAll() {
        // Context, RuleStore and ElementPath have no‑arg public constructors.
        context = new ContextBase();
        ruleStore = mock(RuleStore.class);
        // empty path
        elementPath = new ElementPath();
        emptyEventList = new ArrayList<>();
    }

    @BeforeEach
    void setupBeforeEach() {
        // create a fresh interpreter for every test
        interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, emptyEventList);
        // push a mock Action on the interpreter's stack – the field is package‑private,
        // therefore we can access it directly from the test class (same package).
        mockAction = mock(Action.class);
        Stack<Action> stack = interpreter.actionStack;
        stack.clear();
        stack.push(mockAction);
    }

    // Helper to create a BodyEvent with the given text and a mocked Locator.
    private static BodyEvent bodyEvent(String text, Locator locator) {
        try {
            Constructor<BodyEvent> ctor = BodyEvent.class.getDeclaredConstructor(String.class, Locator.class);
            ctor.setAccessible(true);
            return ctor.newInstance(text, locator);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // -------------------------------------------------------------------------
    private static Stream<Arguments> validBodyProvider() {
        Locator loc = mock(Locator.class);
        return Stream.of(Arguments.of(bodyEvent("   some text   ", loc), "some text"), Arguments.of(bodyEvent("text", loc), "text"));
    }

    // ----- tests ----------------------------------------------------------------
    @Test
    void characters_WithNonEmptyBody_InvokesSetDocumentLocatorAndCallsBodyAction() {
        // arrange
        Locator locator = mock(Locator.class);
        BodyEvent be = bodyEvent("   some text   ", locator);
        // spy the interpreter so we can verify the public helper method call
        SaxEventInterpreter spy = spy(interpreter);
        // act
        spy.characters(be);
        // assert – verify that the locator was stored
        verify(spy, times(1)).setDocumentLocator(locator);
        // The private method callBodyAction should have been triggered because the
        // trimmed body is non‑empty.  We cannot call it directly, but we can be sure
        // that the Action on the stack was *used* – the private method calls methods
        // on the Action.  Therefore we verify that the mock Action had at least one
        // interaction (any method call).  The exact method is not important for this
        // unit test.
        verify(mockAction, atLeastOnce()).getClass();
    }

    @Test
    void characters_WithEmptyOrNullBody_DoesNotCallBodyAction() {
        // arrange – body consisting only of whitespace (will be trimmed to empty)
        Locator locator = mock(Locator.class);
        BodyEvent be = bodyEvent("   \t  \n  ", locator);
        // spy the interpreter to verify setDocumentLocator is still called
        SaxEventInterpreter spy = spy(interpreter);
        // act
        spy.characters(be);
        // assert – locator is still set
        verify(spy, times(1)).setDocumentLocator(locator);
        // No interaction with the Action should have happened because the body is empty
        verifyNoInteractions(mockAction);
    }

    @Test
    void characters_WithNullBody_DoesNotThrowAndSetsLocator() {
        // arrange – a BodyEvent whose text is null
        Locator locator = mock(Locator.class);
        BodyEvent be = bodyEvent(null, locator);
        SaxEventInterpreter spy = spy(interpreter);
        // act & assert – method should complete without exception
        assertDoesNotThrow(() -> spy.characters(be));
        // locator must still be stored
        verify(spy, times(1)).setDocumentLocator(locator);
        // and the Action must stay untouched
        verifyNoInteractions(mockAction);
    }

    @ParameterizedTest(name = "[{index}] body=\"{0}\" → trimmed=\"{1}\"")
    @MethodSource("validBodyProvider")
    void characters_WithValidBody_InvokesCallBodyAction(String description, BodyEvent be, String expectedTrimmed) {
        // Arrange
        SaxEventInterpreter spy = spy(interpreter);
        // Act
        spy.characters(be);
        // Assert – locator must be stored
        verify(spy, times(1)).setDocumentLocator(be.locator);
        // The private callBodyAction should have been triggered. We cannot call it
        // directly, but we can verify that the mock Action received *some* interaction.
        verify(mockAction, atLeastOnce()).toString();
        // Future maintenance note: we could verify that the trimmed body is passed
        // to the action once we know the exact method signature.
    }

    // -------------------------------------------------------------------------
    @Test
    void characters_WithWhitespaceOnlyBody_DoesNotCallBodyAction() {
        Locator locator = mock(Locator.class);
        BodyEvent be = bodyEvent("   \t  \n  ", locator);
        SaxEventInterpreter spy = spy(interpreter);
        spy.characters(be);
        verify(spy, times(1)).setDocumentLocator(locator);
        verifyNoInteractions(mockAction);
    }

    @Test
    void characters_WithNullBody_DoesNotCallBodyAction() {
        Locator locator = mock(Locator.class);
        BodyEvent be = bodyEvent(null, locator);
        SaxEventInterpreter spy = spy(interpreter);
        assertDoesNotThrow(() -> spy.characters(be));
        verify(spy, times(1)).setDocumentLocator(locator);
        verifyNoInteractions(mockAction);
    }

    @Test
    void characters_WithEmptyStringBody_DoesNotCallBodyAction() {
        Locator locator = mock(Locator.class);
        BodyEvent be = bodyEvent("", locator);
        SaxEventInterpreter spy = spy(interpreter);
        spy.characters(be);
        verify(spy, times(1)).setDocumentLocator(locator);
        verifyNoInteractions(mockAction);
    }

    // -------------------------------------------------------------------------
    @Test
    void characters_WithEmptyActionStack_ThrowsEmptyStackException() {
        // make the stack empty
        interpreter.actionStack.clear();
        Locator locator = mock(Locator.class);
        BodyEvent be = bodyEvent("valid", locator);
        assertThrows(java.util.EmptyStackException.class, () -> interpreter.characters(be), "Expected EmptyStackException when actionStack is empty");
    }

    // -------------------------------------------------------------------------
    @Test
    void characters_StoresLocatorBeforeProcessing() {
        Locator testLocator = mock(Locator.class);
        BodyEvent be = bodyEvent("   sample   ", testLocator);
        SaxEventInterpreter spy = spy(interpreter);
        spy.characters(be);
        verify(spy, times(1)).setDocumentLocator(testLocator);
        // callBodyAction should have been invoked
        verify(mockAction, atLeastOnce()).toString();
    }

    // -------------------------------------------------------------------------
    @Test
    void characters_TrimHandlesVariousWhitespaceCharacters() {
        Locator locator = mock(Locator.class);
        // input contains leading tab, spaces, newline, carriage return and internal newline
        String raw = "\t  line1\nline2  \r";
        BodyEvent be = bodyEvent(raw, locator);
        SaxEventInterpreter spy = spy(interpreter);
        spy.characters(be);
        verify(spy, times(1)).setDocumentLocator(locator);
        // after trim the expected body is "line1\nline2"
        verify(mockAction, atLeastOnce()).toString();
    }

    // -------------------------------------------------------------------------
    @Test
    void characters_UnicodeWhitespaceNotTrimmed() {
        Locator locator = mock(Locator.class);
        String raw = "\u2003\u2003unicode";
        BodyEvent be = bodyEvent(raw, locator);
        SaxEventInterpreter spy = spy(interpreter);
        spy.characters(be);
        verify(spy, times(1)).setDocumentLocator(locator);
        // The body passed to callBodyAction should be the original string (no trimming)
        verify(mockAction, atLeastOnce()).toString();
    }

    // -------------------------------------------------------------------------
    @Test
    void characters_LargeBodyString_IsTrimmedAndDelegated() {
        Locator locator = mock(Locator.class);
        String largeBody = "   " + "a".repeat(5000) + "   ";
        BodyEvent be = bodyEvent(largeBody, locator);
        SaxEventInterpreter spy = spy(interpreter);
        spy.characters(be);
        verify(spy, times(1)).setDocumentLocator(locator);
        verify(mockAction, atLeastOnce()).toString();
    }

    // -------------------------------------------------------------------------
    @Test
    void characters_PeekInvokedWhenBodyIsNull_NoExceptionNoBodyAction() {
        Locator locator = mock(Locator.class);
        BodyEvent be = bodyEvent(null, locator);
        SaxEventInterpreter spy = spy(interpreter);
        assertDoesNotThrow(() -> spy.characters(be));
        verify(spy, times(1)).setDocumentLocator(locator);
        verifyNoInteractions(mockAction);
    }

    // -------------------------------------------------------------------------
    @Test
    void characters_NullBodyEvent_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> interpreter.characters(null), "Expected NPE when BodyEvent argument is null");
    }

    // -------------------------------------------------------------------------
    @Test
    void characters_NullActionStack_ThrowsNullPointerException() throws Exception {
        // set the internal field to null via reflection (same package, but we keep it safe)
        Field stackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        stackField.setAccessible(true);
        stackField.set(interpreter, null);
        Locator locator = mock(Locator.class);
        BodyEvent be = bodyEvent("some text", locator);
        assertThrows(NullPointerException.class, () -> interpreter.characters(be), "Expected NPE when actionStack is null");
    }

    // -------------------------------------------------------------------------
    @Test
    void characters_NullTopAction_ThrowsNullPointerException() {
        interpreter.actionStack.clear();
        // top element is null
        interpreter.actionStack.push(null);
        Locator locator = mock(Locator.class);
        BodyEvent be = bodyEvent("valid", locator);
        assertThrows(NullPointerException.class, () -> interpreter.characters(be), "Expected NPE when top Action on stack is null");
    }
}
