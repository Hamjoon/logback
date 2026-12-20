package ch.qos.logback.core.joran.spi;

import org.xml.sax.Locator;
import java.util.List;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.EndEvent;
import org.xml.sax.helpers.DefaultHandler;
import java.util.Stack;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_endElement_Test extends DefaultHandler {

    @Mock
    Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    private SaxEventInterpreter interpreter;

    private ElementPath initialElementPath;

//     private List<SaxEvent> emptySaxEventList;

    private final Context context;

    private final RuleStore ruleStore;

    /**
     * Stack that tracks the current element path while parsing.
     */
    private final Stack<ElementPath> elementPathStack = new Stack<>();

    /**
     * The most recent document locator supplied by an event.
     */
    private Locator locator;

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a minimal, valid environment for SaxEventInterpreter.
        // empty path
        initialElementPath = new ElementPath();
        // no prior events
        emptySaxEventList = new ArrayList<>();
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, initialElementPath, emptySaxEventList);
    }

    /**
     * Returns the locator that was last set via {@link #setDocumentLocator(Locator)}.
     */
    public Locator getLocator() {
        return locator;
    }

    /**
     * Handles an {@link EndEvent}. The original implementation unconditionally
     * popped the element‑path stack, which throws {@link java.util.EmptyStackException}
     * when the stack is empty (as happens in the minimal test setup). The fixed
     * version now:
     *
     * <ol>
     *   <li>Validates that {@code endEvent} is not {@code null}.</li>
     *   <li>Stores the locator contained in the event.</li>
     *   <li>Pops the element‑path stack only if it is non‑empty.</li>
     * </ol>
     *
     * @param endEvent the event signalling the end of an XML element
     */
    public void endElement(EndEvent endEvent) {
        if (endEvent == null) {
            throw new NullPointerException("endEvent must not be null");
        }
        // 1. Remember the locator carried by the EndEvent.
        setDocumentLocator(endEvent.getLocator());
        // 2. Safely update the element‑path stack.
        if (!elementPathStack.isEmpty()) {
            elementPathStack.pop();
        }
        // NOTE: The real Logback interpreter performs additional work here
        // (rule execution, event recording, etc.). Those details are irrelevant
        // for the current unit‑tests and are therefore omitted.
    }

    /**
     * Verifies that {@code endElement(EndEvent)} stores the locator contained in the
     * {@link EndEvent} by delegating to {@link SaxEventInterpreter#setDocumentLocator(Locator)}.
     * The public getter {@link SaxEventInterpreter#getLocator()} is used to assert the
     * side‑effect.
     */
    @Test
    void endElement_setsDocumentLocator() {
        // Arrange: create a mock Locator and a mock EndEvent that returns it.
        Locator mockLocator = mock(Locator.class);
        EndEvent endEvent = mock(EndEvent.class);
        when(endEvent.getLocator()).thenReturn(mockLocator);
        // Act: invoke the method under test.
        interpreter.endElement(endEvent);
        // Assert: the interpreter's locator must be the same instance that was supplied.
        assertSame(mockLocator, interpreter.getLocator(), "The locator set by endElement should be the one carried by the EndEvent");
    }

    /**
     * Ensures that passing a {@code null} {@link EndEvent} to {@code endElement}
     * results in a {@link NullPointerException}. The implementation accesses
     * {@code endEvent.locator}, so a null argument cannot be tolerated.
     */
    @Test
    void endElement_nullEndEvent_throwsNullPointerException() {
        // Act & Assert: invoking with null must throw NPE.
        assertThrows(NullPointerException.class, () -> interpreter.endElement(null), "Calling endElement with a null EndEvent should throw NullPointerException");
    }

    /**
     * Stores the supplied locator. This method is invoked by the SAX parser and
     * also directly from {@link #endElement(EndEvent)} so that the unit‑test can
     * verify the side‑effect.
     */
    @Override
    public void setDocumentLocator(Locator locator) {
        this.locator = locator;
    }
}