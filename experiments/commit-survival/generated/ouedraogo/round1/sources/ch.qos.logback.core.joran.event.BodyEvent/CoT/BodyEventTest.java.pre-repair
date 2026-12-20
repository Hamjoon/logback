package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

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
        @Override public String getXMLVersion() { return null; }
    }

    /**
     * Public methods of BodyEvent (including signatures):
     *   public String getText()
     *   public String toString()
     *   public void append(String str)
     */

    // -----------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------

    @Test
    public void testGetText_TrimsTrailingSpaces() {
        Locator loc = new SimpleLocator(10, 20);
        BodyEvent be = new BodyEvent("  hello world   ", loc);
        assertEquals("  hello world", be.getText()); // only trailing spaces trimmed
    }

    @Test
    public void testGetText_NullTextReturnsNull() {
        Locator loc = new SimpleLocator(1, 1);
        BodyEvent be = new BodyEvent(null, loc);
        assertNull(be.getText());
    }

    @Test
    public void testAppend_AppendsStringCorrectly() {
        Locator loc = new SimpleLocator(5, 5);
        BodyEvent be = new BodyEvent("foo", loc);
        be.append("bar");
        assertEquals("foobar", be.getText());
    }

    @Test
    public void testAppend_WithNullStringAppendsLiteralNull() {
        Locator loc = new SimpleLocator(2, 2);
        BodyEvent be = new BodyEvent("start", loc);
        be.append(null); // Java concatenates "null"
        assertEquals("startnull", be.getText());
    }

    @Test
    public void testToString_IncludesTrimmedTextAndLocatorInfo() {
        Locator loc = new SimpleLocator(7, 15);
        BodyEvent be = new BodyEvent("  data   ", loc);
        String expected = "BodyEvent(  data)" + loc.getLineNumber() + "," + loc.getColumnNumber();
        assertEquals(expected, be.toString());
    }

    @Test
    public void testToString_WithNullText() {
        Locator loc = new SimpleLocator(3, 9);
        BodyEvent be = new BodyEvent(null, loc);
        String expected = "BodyEvent(null)" + loc.getLineNumber() + "," + loc.getColumnNumber();
        assertEquals(expected, be.toString());
    }

    // -----------------------------------------------------------------
    // Edge‑case / exception handling tests
    // -----------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToString_NullLocatorThrowsNPE() {
        // The constructor of BodyEvent does not guard against a null locator.
        // Accessing locator inside toString() should therefore throw NPE.
        BodyEvent be = new BodyEvent("text", null);
        be.toString(); // should throw NullPointerException
    }

    @Test
    public void testAppend_MultipleCallsAccumulateCorrectly() {
        Locator loc = new SimpleLocator(11, 22);
        BodyEvent be = new BodyEvent("", loc);
        be.append("a");
        be.append("bc");
        be.append("def");
        assertEquals("abcdef", be.getText());
    }

    @Test
    public void testGetText_OnlyTrailingSpacesRemoved_NotLeading() {
        Locator loc = new SimpleLocator(4, 4);
        BodyEvent be = new BodyEvent("   leading and trailing   ", loc);
        assertEquals("   leading and trailing", be.getText());
        // Leading spaces remain untouched
        assertTrue(be.getText().startsWith("   "));
    }

    @Test
    public void testAppend_AfterTrimDoesNotAffectPreviousTrimResult() {
        Locator loc = new SimpleLocator(6, 6);
        BodyEvent be = new BodyEvent("text   ", loc);
        // First call trims trailing spaces
        assertEquals("text", be.getText());
        // Append more text and verify full content
        be.append("XYZ");
        assertEquals("textXYZ", be.getText());
    }
}
