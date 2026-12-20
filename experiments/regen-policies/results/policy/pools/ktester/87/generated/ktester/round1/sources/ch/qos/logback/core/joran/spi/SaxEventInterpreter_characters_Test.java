package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.util.EmptyStackException;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Constructor;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_characters_Test {

    private SaxEventInterpreter interpreter;

    private Stack<Action> actionStack;

    @Mock
    private Context mockContext;

    @Mock
    private RuleStore mockRuleStore;

    @Mock
    private Locator mockLocator;

    @Mock
    private Action mockAction;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // The constructor used in the original project takes (Context, RuleStore,
        // ElementPath, List<SaxEvent>).  For the purpose of testing characters(),
        // only the actionStack field is relevant.
//         List<SaxEvent> emptyEvents = new ArrayList<>();
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, new ElementPath(), emptyEvents);
        // Initialise a non‑empty actionStack containing a mock Action.
        Field stackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        stackField.setAccessible(true);
        actionStack = new Stack<>();
        actionStack.push(mockAction);
        stackField.set(interpreter, actionStack);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid interaction bleed‑through.
        reset(mockContext, mockRuleStore, mockLocator, mockAction);
    }

    /**
     * Helper that creates a {@link BodyEvent} instance via reflection because the
     * constructor is package‑private (not public) in {@code ch.qos.logback.core.joran.event}.
     */
    private BodyEvent createBodyEvent(String body, Locator locator) throws Exception {
        Constructor<BodyEvent> ctor = BodyEvent.class.getDeclaredConstructor(String.class, Locator.class);
        ctor.setAccessible(true);
        return ctor.newInstance(body, locator);
    }

//     @Test
//     void characters_withNonNullTrimmedBody_callsActionBody() {
//         // Given
//         String rawBody = "   some text   ";
//         BodyEvent be = createBodyEvent(rawBody, mockLocator);
//         // When
//         interpreter.characters(be);
//         // Then
//         // The body should be trimmed before being passed to the Action.
//         verify(mockAction, times(1)).body(any(Locator.class), eq("some text"));
//     }

//     @Test
//     void characters_withNullBody_doesNotCallActionBody() {
//         // Given
//         BodyEvent be = createBodyEvent(null, mockLocator);
//         // When
//         interpreter.characters(be);
//         // Then
//         verify(mockAction, never()).body(any(Locator.class), anyString());
//     }

//     @Test
//     void characters_withWhitespaceOnlyBody_doesNotCallActionBody() {
//         // Given
//         BodyEvent be = createBodyEvent("   \t\n  ", mockLocator);
//         // When
//         interpreter.characters(be);
//         // Then
//         verify(mockAction, never()).body(any(Locator.class), anyString());
//     }

//     @Test
//     void characters_whenBodyIsNull_doesNotInvokeCallBodyAction_andDoesNotThrow() {
//         // Given – a BodyEvent whose text is null.
//         BodyEvent be = createBodyEvent(null, mockLocator);
//         // When – invoke characters()
//         interpreter.characters(be);
//         // Then – no interaction with the Action and no exception.
//         verify(mockAction, never()).body(any(Locator.class), anyString());
//     }

    @Test
    void characters_whenBodyEventIsNull_throwsNullPointerException() {
        // Given – a null BodyEvent reference.
        BodyEvent be = null;
        // When / Then – a NullPointerException should be thrown because the method
        // tries to access be.locator.
        assertThrows(NullPointerException.class, () -> interpreter.characters(be));
    }

    @Test
    void characters_whenActionStackIsNull_throwsNullPointerException() throws Exception {
        // Given – set the private actionStack field to null.
        Field stackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        stackField.setAccessible(true);
        stackField.set(interpreter, null);
        BodyEvent be = createBodyEvent("some", mockLocator);
        // When / Then – a NullPointerException is expected when peek() is called.
        assertThrows(NullPointerException.class, () -> interpreter.characters(be));
    }

    @Test
    void characters_whenActionStackIsEmpty_throwsEmptyStackException() throws Exception {
        // Given – replace the stack with an empty one.
        Field stackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        stackField.setAccessible(true);
        Stack<Action> emptyStack = new Stack<>();
        stackField.set(interpreter, emptyStack);
        BodyEvent be = createBodyEvent("nonEmpty", mockLocator);
        // When / Then – Stack.peek() on an empty stack throws EmptyStackException.
        assertThrows(EmptyStackException.class, () -> interpreter.characters(be));
    }

    @Test
    void characters_whenApplicableActionIsNull_throwsNullPointerException() throws Exception {
        // Given – a stack whose top element is null.
        Field stackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        stackField.setAccessible(true);
        Stack<Action> stackWithNull = new Stack<>();
        // peek() will return null
        stackWithNull.push(null);
        stackField.set(interpreter, stackWithNull);
        BodyEvent be = createBodyEvent("   data   ", mockLocator);
        // When / Then – callBodyAction will dereference the null Action and throw NPE.
        assertThrows(NullPointerException.class, () -> interpreter.characters(be));
    }
}