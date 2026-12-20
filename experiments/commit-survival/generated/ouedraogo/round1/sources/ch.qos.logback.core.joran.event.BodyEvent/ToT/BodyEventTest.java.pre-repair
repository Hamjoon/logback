package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 test suite for {@link BodyEvent}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal and edge cases for {@link BodyEvent#getText()} (trimming, null handling).</li>
 *   <li>Correct formatting of {@link BodyEvent#toString()} including locator information.</li>
 *   <li>Behaviour of {@link BodyEvent#append(String)} with normal strings, empty strings,
 *       and {@code null} arguments.</li>
 * </ul>
 */
public class BodyEventTest {

    /** Helper to create a mock {@link Locator} with given line/column numbers. */
    private Locator mockLocator(int line, int column) {
        Locator locator = Mockito.mock(Locator.class);
        Mockito.when(locator.getLineNumber()).thenReturn(line);
        Mockito.when(locator.getColumnNumber()).thenReturn(column);
        return locator;
    }

    // -------------------------------------------------------------------------
    // Tests for getText()
    // -------------------------------------------------------------------------

    @Test
    public void getText_trimsBothLeadingAndTrailingSpaces() {
        Locator loc = mockLocator(1, 1);
        BodyEvent ev = new BodyEvent("   hello world   ", loc);
        assertEquals("hello world", ev.getText());
    }

    @Test
    public void getText_returnsNullWhenUnderlyingTextIsNull() {
        Locator loc = mockLocator(2, 5);
        BodyEvent ev = new BodyEvent(null, loc);
        assertNull(ev.getText());
    }

    @Test
    public void getText_returnsEmptyStringWhenTextIsOnlySpaces() {
        Locator loc = mockLocator(3, 3);
        BodyEvent ev = new BodyEvent("    ", loc);
        assertEquals("", ev.getText());
    }

    // -------------------------------------------------------------------------
    // Tests for toString()
    // -------------------------------------------------------------------------

    @Test
    public void toString_includesTrimmedTextAndLocatorInfo() {
        Locator loc = mockLocator(10, 20);
        BodyEvent ev = new BodyEvent("  sample text  ", loc);
        String expected = "BodyEvent(sample text)10,20";
        assertEquals(expected, ev.toString());
    }

    @Test
    public void toString_handlesNullTextGracefully() {
        Locator loc = mockLocator(42, 7);
        BodyEvent ev = new BodyEvent(null, loc);
        // When text is null, getText() returns null, so the string "null" appears.
        String expected = "BodyEvent(null)42,7";
        assertEquals(expected, ev.toString());
    }

    // -------------------------------------------------------------------------
    // Tests for append(String)
    // -------------------------------------------------------------------------

    @Test
    public void append_concatenatesStringAndKeepsTrimmingBehaviour() {
        Locator loc = mockLocator(5, 5);
        BodyEvent ev = new BodyEvent("first", loc);
        ev.append(" second");
        ev.append("   "); // trailing spaces should be trimmed by getText()
        assertEquals("first second", ev.getText());
    }

    @Test
    public void append_withEmptyStringLeavesTextUnchanged() {
        Locator loc = mockLocator(8, 8);
        BodyEvent ev = new BodyEvent("unchanged", loc);
        ev.append("");
        assertEquals("unchanged", ev.getText());
    }

    @Test
    public void append_withNullArgumentProducesLiteralNullString() {
        Locator loc = mockLocator(9, 9);
        BodyEvent ev = new BodyEvent("start", loc);
        ev.append(null); // results in "startnull"
        // getText() will trim, but there is no whitespace to remove.
        assertEquals("startnull", ev.getText());
    }

    // -------------------------------------------------------------------------
    // Additional behavioural checks
    // -------------------------------------------------------------------------

    @Test
    public void multipleAppendsAccumulateCorrectly() {
        Locator loc = mockLocator(11, 22);
        BodyEvent ev = new BodyEvent("A", loc);
        ev.append("B");
        ev.append("C");
        ev.append(" D ");
        assertEquals("ABCD", ev.getText());
    }

    @Test
    public void toString_reflectsAppendedChanges() {
        Locator loc = mockLocator(13, 31);
        BodyEvent ev = new BodyEvent("init", loc);
        ev.append(" appended");
        String expected = "BodyEvent(init appended)13,31";
        assertEquals(expected, ev.toString());
    }
}
