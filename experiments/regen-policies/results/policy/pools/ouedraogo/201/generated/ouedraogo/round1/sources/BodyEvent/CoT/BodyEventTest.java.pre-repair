package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.Locator;

/**
 * Unit tests for {@link BodyEvent}.
 */
public class BodyEventTest {

    /**
     * Simple concrete implementation of {@link Locator} used only for testing.
     */
    private static class SimpleLocator implements Locator {
        private final int lineNumber;
        private final int columnNumber;

        SimpleLocator(int lineNumber, int columnNumber) {
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
        }

        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return lineNumber; }
        @Override public int getColumnNumber() { return columnNumber; }
        @Override public int getCharacterOffset() { return -1; }
        @Override public String getEncoding() { return null; }
    }

    // -----------------------------------------------------------------------
    // Public methods of BodyEvent (extracted)
    // -----------------------------------------------------------------------
    // public String getText()
    // public String toString()
    // public void append(String str)

    // -----------------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testGetText_TrimsTrailingAndLeadingSpaces() {
        Locator loc = new SimpleLocator(1, 1);
        BodyEvent be = new BodyEvent("  hello world  ", loc);
        assertEquals("hello world", be.getText());
    }

    @Test
    public void testGetText_NullTextReturnsNull() {
        Locator loc = new SimpleLocator(2, 2);
        BodyEvent be = new BodyEvent(null, loc);
        assertNull(be.getText());
    }

    @Test
    public void testGetText_EmptyStringReturnsEmpty() {
        Locator loc = new SimpleLocator(3, 3);
        BodyEvent be = new BodyEvent("", loc);
        assertEquals("", be.getText());
    }

    @Test
    public void testAppend_ConcatenatesString() {
        Locator loc = new SimpleLocator(4, 4);
        BodyEvent be = new BodyEvent("foo", loc);
        be.append("bar");
        assertEquals("foobar", be.getText());
    }

    @Test
    public void testAppend_NullArgumentResultsInLiteralNull() {
        Locator loc = new SimpleLocator(5, 5);
        BodyEvent be = new BodyEvent("foo", loc);
        be.append(null);
        // Java string concatenation treats null as the literal "null"
        assertEquals("foonull", be.getText());
    }

    @Test
    public void testToString_UsesTrimmedTextAndLocatorInfo() {
        Locator loc = new SimpleLocator(10, 20);
        BodyEvent be = new BodyEvent("  abc  ", loc);
        String expected = "BodyEvent(abc)10,20";
        assertEquals(expected, be.toString());
    }

    // -----------------------------------------------------------------------
    // Edge‑case & exception handling tests
    // -----------------------------------------------------------------------

    @Test
    public void testAppend_OnInitiallyNullTextCreatesLiteralNullPrefix() {
        Locator loc = new SimpleLocator(6, 6);
        BodyEvent be = new BodyEvent(null, loc);
        be.append("test");
        // null + "test" -> "nulltest"
        assertEquals("nulltest", be.getText());
    }

    @Test(expected = NullPointerException.class)
    public void testToString_WithNullLocatorThrowsNPE() {
        // BodyEvent allows a null locator (it is passed to SaxEvent), but
        // toString() dereferences it, so a NPE is expected.
        BodyEvent be = new BodyEvent("data", null);
        // This call should throw NullPointerException
        be.toString();
    }

    @Test
    public void testGetText_AfterMultipleAppendsAndTrims() {
        Locator loc = new SimpleLocator(7, 7);
        BodyEvent be = new BodyEvent(" start ", loc);
        be.append(" middle ");
        be.append("end   ");
        // The internal text becomes " start  middle end   "
        // getText() should trim both ends
        assertEquals("start  middle end", be.getText());
    }

    @Test
    public void testToString_WithWhitespaceOnlyText() {
        Locator loc = new SimpleLocator(8, 8);
        BodyEvent be = new BodyEvent("   \t  ", loc);
        // After trimming, text becomes empty string
        assertEquals("", be.getText());
        String expected = "BodyEvent()8,8";
        assertEquals(expected, be.toString());
    }
}
