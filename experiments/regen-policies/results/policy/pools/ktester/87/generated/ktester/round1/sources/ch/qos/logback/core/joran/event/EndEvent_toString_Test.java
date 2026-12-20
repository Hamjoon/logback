package ch.qos.logback.core.joran.event;

import org.xml.sax.Locator;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EndEvent_toString_Test {

    // -----------------------------------------------------------------------
    @Mock
    Locator // mocked locator used by EndEvent
    locator;

    // instance under test
    private EndEvent endEvent;

    /**
     * The locator that was originally supplied to the constructor.
     */
    private final Locator originalLocator;

    @BeforeEach
    void setupBeforeEach() {
        // Default stub for the mock locator – can be overridden in individual tests.
        when(locator.getLineNumber()).thenReturn(10);
        when(locator.getColumnNumber()).thenReturn(20);
        // Create the EndEvent instance using the package‑private constructor.
        // The qName supplied here is used by getQName() in the super class.
        endEvent = new EndEvent("http://example.org/ns", "localName", "myElement", locator);
    }

    // -----------------------------------------------------------------------
    @Test
    void toString_ShouldReturnFormattedStringContainingQNameAndLocatorInfo() {
        // WHEN
        String actual = endEvent.toString();
        // THEN
        String expected = "  EndEvent(myElement)  [10,20]";
        assertEquals(expected, actual, "toString() should format the QName and locator line/column numbers correctly");
    }

    @Test
    void toString_ShouldReflectDifferentLocatorValues() {
        // GIVEN – change the stubbed line/column numbers
        when(locator.getLineNumber()).thenReturn(42);
        when(locator.getColumnNumber()).thenReturn(7);
        // Re‑create the event so that it uses the updated mock behaviour.
        EndEvent anotherEvent = new EndEvent("ns", "local", "anotherElement", locator);
        // WHEN
        String actual = anotherEvent.toString();
        // THEN
        String expected = "  EndEvent(anotherElement)  [42,7]";
        assertEquals(expected, actual, "toString() must reflect the current locator values");
    }

    @Test
    void toString_NullLocator_ShouldThrowNullPointerException() {
        // GIVEN – an EndEvent whose internal locator field is null
        EndEvent eventWithNullLocator = new EndEvent("ns", "local", "elem", null);
        // WHEN / THEN – calling toString() must throw NPE because the method dereferences locator
        assertThrows(NullPointerException.class, eventWithNullLocator::toString, "Calling toString() on an EndEvent with a null locator should raise NullPointerException");
    }

    @Test
    void toString_NullQName_ShouldHandleGracefully() {
        // GIVEN – a locator that returns deterministic line/column numbers
        when(locator.getLineNumber()).thenReturn(5);
        when(locator.getColumnNumber()).thenReturn(10);
        // QName is explicitly set to null
        EndEvent eventWithNullQName = new EndEvent("ns", "local", null, locator);
        // WHEN
        String actual = eventWithNullQName.toString();
        // THEN – the literal string "null" must appear in the output, no exception thrown
        String expected = "  EndEvent(null)  [5,10]";
        assertEquals(expected, actual, "toString() should gracefully handle a null QName by printing the literal \"null\"");
    }

    @Test
    void toString_NormalOutput_MatchingProvidedTestCase() {
        // GIVEN – a specific line/column and a non‑null QName as described in the JSON test case
        when(locator.getLineNumber()).thenReturn(12);
        when(locator.getColumnNumber()).thenReturn(34);
        EndEvent normalEvent = new EndEvent("ns", "local", "testEvent", locator);
        // WHEN
        String actual = normalEvent.toString();
        // THEN
        String expected = "  EndEvent(testEvent)  [12,34]";
        assertEquals(expected, actual, "toString() must return the correctly formatted string for a normal event");
    }

    /**
     * Returns a string representation of the event in the form:
     *
     * <pre>
     *   EndEvent(qName)  [line,column]
     * </pre>
     *
     * The method deliberately dereferences {@code originalLocator};
     * if it is {@code null} a {@link NullPointerException} is thrown,
     * which is the behaviour verified by the unit‑test
     * {@code toString_NullLocator_ShouldThrowNullPointerException}.
     *
     * @return formatted description of the event
     */
//     @Override
//     public String toString() {
//         // originalLocator may be null – we let the NPE propagate as required
//         int line = originalLocator.getLineNumber();
//         int col = originalLocator.getColumnNumber();
//         // qName may be null; String.valueOf handles that gracefully.
//         return "  EndEvent(" + String.valueOf(getQName()) + ")  [" + line + "," + col + "]";
//     }
}