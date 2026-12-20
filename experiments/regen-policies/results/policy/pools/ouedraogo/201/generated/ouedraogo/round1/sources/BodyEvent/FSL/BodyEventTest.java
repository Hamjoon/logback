package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;
import org.mockito.Mockito;
import org.xml.sax.Locator;

/**
 * Unit tests for {@link BodyEvent}.
 *
 * The tests cover:
 * <ul>
 *   <li>Constructor behaviour (text and locator storage)</li>
 *   <li>{@link BodyEvent#getText()} trimming logic</li>
 *   <li>{@link BodyEvent#append(String)} concatenation behaviour</li>
 *   <li>{@link BodyEvent#toString()} formatting, including locator line/column numbers</li>
 * </ul>
 */
public class BodyEventTest {

    /** Helper to create a mock Locator with given line/column numbers. */
    private Locator mockLocator(int line, int column) {
        Locator locator = Mockito.mock(Locator.class);
        Mockito.when(locator.getLineNumber()).thenReturn(line);
        Mockito.when(locator.getColumnNumber()).thenReturn(column);
        return locator;
    }

    @Test
    public void testGetText_TrimsLeadingAndTrailingWhitespace() {
        Locator loc = mockLocator(1, 1);
        BodyEvent ev = new BodyEvent("   foo bar   ", loc);
        assertEquals("foo bar", ev.getText());

        ev = new BodyEvent("\t\nfoo\t\n", loc);
        assertEquals("foo", ev.getText());

        ev = new BodyEvent("noSpaces", loc);
        assertEquals("noSpaces", ev.getText());
    }

    @Test
    public void testGetText_NullInputReturnsNull() {
        Locator loc = mockLocator(10, 20);
        BodyEvent ev = new BodyEvent(null, loc);
        assertNull(ev.getText());
    }

    @Test
    public void testAppend_ConcatenatesStrings() {
        Locator loc = mockLocator(5, 5);
        BodyEvent ev = new BodyEvent("foo", loc);
        ev.append("bar");
        assertEquals("foobar", ev.getText());

        ev.append(" baz");
        assertEquals("foobar baz", ev.getText());
    }

    @Test
    public void testAppend_WithNullArgumentAppendsLiteralNull() {
        Locator loc = mockLocator(2, 2);
        BodyEvent ev = new BodyEvent("start", loc);
        ev.append(null);
        // In Java, string concatenation with null yields the string "null"
        assertEquals("startnull", ev.getText());
    }

    @Test
    public void testToString_UsesTrimmedTextAndLocatorPosition() {
        Locator loc = mockLocator(42, 7);
        BodyEvent ev = new BodyEvent("  spaced text  ", loc);
        String expected = "BodyEvent(spaced text)42,7";
        assertEquals(expected, ev.toString());
    }

    @Test
    public void testToString_EmptyAndNullTexts() {
        Locator loc = mockLocator(1, 1);
        BodyEvent evEmpty = new BodyEvent("", loc);
        assertEquals("BodyEvent()1,1", evEmpty.toString());

        BodyEvent evNull = new BodyEvent(null, loc);
        // getText() returns null, which when concatenated results in the string "null"
        assertEquals("BodyEvent(null)1,1", evNull.toString());
    }

    @Test
    public void testLocatorIsStoredAndAccessibleViaSuperClass() {
        Locator loc = mockLocator(99, 100);
        BodyEvent ev = new BodyEvent("data", loc);
        // SaxEvent provides getLocator()
        assertSame(loc, ev.getLocator());
        // also the public field is accessible
        assertSame(loc, ev.locator);
    }

    @Test
    public void testMultipleAppendsAndTrimInteraction() {
        Locator loc = mockLocator(3, 3);
        BodyEvent ev = new BodyEvent("   leading", loc);
        ev.append(" and trailing   ");
        // After appends the raw text is "   leading and trailing   "
        // getText() trims both ends
        assertEquals("leading and trailing", ev.getText());
        // toString must reflect the trimmed version
        assertEquals("BodyEvent(leading and trailing)3,3", ev.toString());
    }

    @Test
    public void testAppendAfterTrimDoesNotAffectStoredTextDirectly() {
        Locator loc = mockLocator(8, 8);
        BodyEvent ev = new BodyEvent("text   ", loc);
        // Initial getText trims the trailing spaces
        assertEquals("text", ev.getText());

        // Append more characters; the original trailing spaces are still part of the internal string
        ev.append("more");
        // Now the internal text is "text   more"
        // getText() should trim only the outer spaces, not the internal ones
        assertEquals("text   more", ev.getText());
    }
}
