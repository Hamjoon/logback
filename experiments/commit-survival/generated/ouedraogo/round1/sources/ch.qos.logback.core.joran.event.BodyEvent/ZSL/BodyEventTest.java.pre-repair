package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Unit tests for {@link BodyEvent}.
 */
public class BodyEventTest {

    /**
     * Helper method to create a mock {@link Locator} that returns the supplied
     * line and column numbers.
     */
    private Locator createLocator(int line, int column) {
        Locator locator = Mockito.mock(Locator.class);
        Mockito.when(locator.getLineNumber()).thenReturn(line);
        Mockito.when(locator.getColumnNumber()).thenReturn(column);
        return locator;
    }

    @Test
    public void getText_trimsLeadingAndTrailingWhitespace() {
        Locator locator = createLocator(1, 1);
        BodyEvent event = new BodyEvent("  hello world  ", locator);
        assertEquals("hello world", event.getText());
    }

    @Test
    public void getText_returnsNullWhenTextIsNull() {
        Locator locator = createLocator(2, 2);
        BodyEvent event = new BodyEvent(null, locator);
        assertNull(event.getText());
    }

    @Test
    public void getText_trimsStringContainingOnlySpacesToEmptyString() {
        Locator locator = createLocator(3, 3);
        BodyEvent event = new BodyEvent("   \t  ", locator);
        assertEquals("", event.getText());
    }

    @Test
    public void append_concatenatesStringsCorrectly() {
        Locator locator = createLocator(4, 4);
        BodyEvent event = new BodyEvent("foo", locator);
        event.append("bar");
        assertEquals("foobar", event.getText());

        // Append another piece and verify trimming still works
        event.append("   baz   ");
        assertEquals("foobar   baz   ".trim(), event.getText());
    }

    @Test
    public void append_onNullInitialTextProducesLiteralNullPrefix() {
        Locator locator = createLocator(5, 5);
        BodyEvent event = new BodyEvent(null, locator);
        event.append("abc");
        // Java concatenates null + "abc" => "nullabc"
        assertEquals("nullabc", event.getText());
    }

    @Test
    public void toString_includesTrimmedTextAndLocatorPosition() {
        Locator locator = createLocator(10, 20);
        BodyEvent event = new BodyEvent("  data  ", locator);
        String expected = "BodyEvent(data)10,20";
        assertEquals(expected, event.toString());
    }

    @Test
    public void toString_handlesNullTextGracefully() {
        Locator locator = createLocator(30, 40);
        BodyEvent event = new BodyEvent(null, locator);
        String expected = "BodyEvent(null)30,40";
        assertEquals(expected, event.toString());
    }

    @Test
    public void toString_reflectsChangesAfterAppend() {
        Locator locator = createLocator(7, 8);
        BodyEvent event = new BodyEvent("first", locator);
        event.append(" second");
        // after append, text becomes "first second"
        String expected = "BodyEvent(first second)7,8";
        assertEquals(expected, event.toString());
    }

    @Test
    public void getText_and_toString_consistencyAfterMultipleOperations() {
        Locator locator = createLocator(15, 25);
        BodyEvent event = new BodyEvent("  start  ", locator);
        assertEquals("start", event.getText());

        event.append(" middle ");
        event.append("end   ");
        // Expected final text before trimming: "start middle end   "
        assertEquals("start middle end".trim(), event.getText());

        String expected = "BodyEvent(start middle end)15,25";
        assertEquals(expected, event.toString());
    }
}
