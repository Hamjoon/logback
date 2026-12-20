package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class BodyEventTest {

    /** Helper to create a mock Locator with given line/column numbers. */
    private Locator mockLocator(int line, int column) {
        Locator loc = mock(Locator.class);
        when(loc.getLineNumber()).thenReturn(line);
        when(loc.getColumnNumber()).thenReturn(column);
        return loc;
    }

    /* -------------------- getText() -------------------- */

    @Test
    public void getText_trimsLeadingAndTrailingSpaces() {
        Locator loc = mockLocator(1, 1);
        BodyEvent be = new BodyEvent("   hello world   ", loc);
        assertEquals("hello world", be.getText());
    }

    @Test
    public void getText_nullTextReturnsNull() {
        Locator loc = mockLocator(2, 2);
        BodyEvent be = new BodyEvent(null, loc);
        assertNull(be.getText());
    }

    @Test
    public void getText_allWhitespaceBecomesEmptyString() {
        Locator loc = mockLocator(3, 3);
        BodyEvent be = new BodyEvent("   \t  \n  ", loc);
        assertEquals("", be.getText());
    }

    /* -------------------- append(String) -------------------- */

    @Test
    public void append_nonNullStringConcatenates() {
        Locator loc = mockLocator(4, 4);
        BodyEvent be = new BodyEvent("foo", loc);
        be.append("bar");
        assertEquals("foobar", be.getText());
    }

    @Test
    public void append_whenInitialTextIsNull_resultsInLiteralNullPrefix() {
        Locator loc = mockLocator(5, 5);
        BodyEvent be = new BodyEvent(null, loc);
        be.append("abc");
        // Java concatenates null + "abc" -> "nullabc"
        assertEquals("nullabc", be.getText());
    }

    @Test
    public void append_nullArgumentAppendsLiteralNull() {
        Locator loc = mockLocator(6, 6);
        BodyEvent be = new BodyEvent("start", loc);
        be.append(null);
        // "start" + null -> "startnull"
        assertEquals("startnull", be.getText());
    }

    /* -------------------- toString() -------------------- */

    @Test
    public void toString_includesTrimmedTextAndLocatorInfo() {
        Locator loc = mockLocator(10, 20);
        BodyEvent be = new BodyEvent("  spaced text  ", loc);
        // Expected format: BodyEvent(trimmedText)line,column
        String expected = "BodyEvent(spaced text)10,20";
        assertEquals(expected, be.toString());
    }

    @Test(expected = NullPointerException.class)
    public void toString_nullLocatorThrowsNPE() {
        // Passing null locator; toString() dereferences locator → NPE
        BodyEvent be = new BodyEvent("any", null);
        be.toString(); // should throw
    }

    /* -------------------- Combination / Integration -------------------- */

    @Test
    public void appendAfterTrimVerification() {
        Locator loc = mockLocator(7, 8);
        BodyEvent be = new BodyEvent("  hello  ", loc);
        // Initial getText() trims
        assertEquals("hello", be.getText());

        // Append more text and verify trimming still works on the new value
        be.append("  world  ");
        // The internal text now is "  hello   world  "
        // getText() should trim the whole string
        assertEquals("hello   world", be.getText());
    }
}
